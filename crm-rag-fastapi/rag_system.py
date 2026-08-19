"""CRM RAG 问答系统的核心实现。

该模块负责初始化通义千问、文本向量模型和 Redis 向量库，并根据
检索结果决定使用知识库上下文回答，还是直接调用大模型回答。
"""

import logging

from langchain.chains import RetrievalQA
from langchain.prompts import PromptTemplate
from langchain_community.chat_models import ChatTongyi
from langchain_community.embeddings import DashScopeEmbeddings
from langchain_community.vectorstores import Redis

from config import Config


logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


class CRMQASystem:
    """封装 CRM 场景下的向量检索与大模型流式问答流程。"""

    def __init__(self):
        # Embedding 模型会将用户问题和知识库文档转换为可比较的向量。
        self.embeddings = DashScopeEmbeddings(
            model=Config.EMBEDDING_MODEL,
            dashscope_api_key=Config.DASHSCOPE_API_KEY,
        )

        # 使用 ChatTongyi，并启用流式输出。
        self.llm = ChatTongyi(
            model_name=Config.LLM_MODEL,
            dashscope_api_key=Config.DASHSCOPE_API_KEY,
            streaming=True,
            model_kwargs={
                "temperature": Config.TEMPERATURE,
                "max_tokens": Config.MAX_TOKENS,
            },
        )

        # 根据配置拼接 Redis 连接地址；有密码时使用认证格式。
        self.redis_url = f"redis://{Config.REDIS_HOST}:{Config.REDIS_PORT}"
        if Config.REDIS_PASSWORD:
            self.redis_url = (
                f"redis://:{Config.REDIS_PASSWORD}"
                f"@{Config.REDIS_HOST}:{Config.REDIS_PORT}"
            )

        # 先声明依赖对象，初始化失败时仍可降级为普通大模型问答。
        self.vector_store = None
        self.qa_chain = None
        self._init_vector_store()
        self._init_qa_chain()

    def _init_vector_store(self):
        """连接 Redis 中已配置的向量索引。"""
        try:
            self.vector_store = Redis(
                embedding=self.embeddings,
                redis_url=self.redis_url,
                index_name=Config.REDIS_INDEX_NAME,
            )
            logger.info("✅ Vector store initialized")
        except Exception as e:
            logger.warning("Vector store not available: %s", e)
            self.vector_store = None

    def _init_qa_chain(self):
        """创建负责检索知识片段并组装提示词的 RetrievalQA 链。"""
        if not self.vector_store:
            # 向量库不可用时不创建检索链，查询阶段会直接调用大模型。
            return

        prompt_template = """
        你是一个CRM系统的智能助手。请基于以下已知信息来回答用户的问题。
        如果已知信息中包含相关内容，请优先使用这些信息来回答。
        如果已知信息中没有相关内容，请使用你自己的知识来回答。

        已知信息：
        {context}

        用户问题：{question}

        请提供准确、专业的回答：
        """
        prompt = PromptTemplate(
            template=prompt_template,
            input_variables=["context", "question"],
        )
        # 每次检索返回相似度最高的 TOP_K 个文档片段。
        retriever = self.vector_store.as_retriever(
            search_kwargs={"k": Config.TOP_K}
        )
        # stuff 模式会将检索到的文档内容合并后一次性交给大模型。
        self.qa_chain = RetrievalQA.from_chain_type(
            llm=self.llm,
            chain_type="stuff",
            retriever=retriever,
            chain_type_kwargs={"prompt": prompt},
            return_source_documents=True,
        )
        logger.info("✅ QA chain initialized")

    def query_stream(self, question):
        """流式回答问题，并通过生成器逐块产出模型生成的文本。"""
        if not self.vector_store:
            # Redis 不可用时跳过 RAG 检索，保证基础问答能力仍然可用。
            yield from self._llm_stream(question)
            return

        # 先只获取最相关的一条文档，用它判断知识库是否命中。
        docs_with_scores = self.vector_store.similarity_search_with_score(
            question,
            k=1,
        )
        has_relevant = False
        if docs_with_scores:
            # 当前返回值按“距离”处理：距离越小，换算后的相似度越高。
            similarity = 1 - docs_with_scores[0][1]
            has_relevant = similarity >= Config.SIMILARITY_THRESHOLD
            logger.info("Best similarity: %.4f", similarity)

        if has_relevant and self.qa_chain:
            # RetrievalQA 本身不直接产出流式结果，因此先检索再手动构造提示词。
            docs = self.vector_store.similarity_search(
                question,
                k=Config.TOP_K,
            )
            # 使用空行分隔不同文档片段，作为提示词中的已知信息。
            context = "\n\n".join(doc.page_content for doc in docs)
            prompt = f"""
            你是一个CRM系统的智能助手。请基于以下已知信息来回答用户的问题。
            如果已知信息中包含相关内容，请优先使用这些信息来回答。
            如果已知信息中没有相关内容，请使用你自己的知识来回答。

            已知信息：
            {context}

            用户问题：{question}

            请提供准确、专业的回答：
            """
            yield from self._llm_stream(prompt)
        else:
            # 没有达到相关性阈值时，不向模型注入可能无关的知识片段。
            yield from self._llm_stream(question)

    def _llm_stream(self, prompt):
        """调用 ChatTongyi 流式生成内容，并统一输出为字符串。"""
        try:
            for chunk in self.llm.stream(prompt):
                # LangChain 消息块通常使用 content 保存本次增量文本。
                if hasattr(chunk, "content"):
                    yield chunk.content
                else:
                    yield str(chunk)
        except Exception as e:
            logger.error("LLM stream error: %s", e)
            yield f"错误: {e}"
