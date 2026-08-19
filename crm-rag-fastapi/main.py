"""CRM RAG 服务的 FastAPI 入口。

对外提供健康检查、SSE 流式问答和普通 JSON 问答三个接口。
"""

from fastapi import FastAPI, HTTPException
from fastapi.responses import StreamingResponse
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import logging
from rag_system import CRMQASystem

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# 创建 Web 应用，并设置 OpenAPI 文档中展示的服务信息。
app = FastAPI(title="CRM RAG API", description="流式问答接口")

# CORS 配置（允许Spring Boot调用）
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 生产环境应指定具体域名
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 请求模型
class QuestionRequest(BaseModel):
    """问答接口共用的请求体。"""

    question: str
    # 可扩展：user_id, session_id 等

# 初始化RAG系统（全局单例）
rag_system = CRMQASystem()

@app.get("/health")
async def health():
    """供部署平台或网关检查服务进程是否存活。"""
    return {"status": "ok"}

@app.post("/ask/stream")
async def ask_stream(request: QuestionRequest):
    """
    流式问答接口，返回 Server-Sent Events (SSE)
    """
    # 提取并校验用户问题，避免无意义地调用检索和模型服务。
    question = request.question
    if not question:
        raise HTTPException(status_code=400, detail="问题不能为空")
    
    logger.info(f"Received question: {question}")
    
    # 生成流式响应
    async def event_generator():
        """将模型输出封装为符合 SSE 协议的数据帧。"""

        # 先发送开始标记
        yield "data: [START]\n\n"
        
        # 逐块生成
        for chunk in rag_system.query_stream(question):
            # 每个chunk作为一条SSE消息
            yield f"data: {chunk}\n\n"
        
        # 结束标记
        yield "data: [END]\n\n"
    
    return StreamingResponse(
        event_generator(),
        media_type="text/event-stream",
        headers={
            "Cache-Control": "no-cache",
            "X-Accel-Buffering": "no",  # 禁用Nginx缓冲
        }
    )

# 如果需要普通JSON响应（非流式）
@app.post("/ask")
async def ask(request: QuestionRequest):
    """
    非流式接口，一次性返回完整回答
    """
    # 非流式接口与流式接口使用相同的输入校验规则。
    question = request.question
    if not question:
        raise HTTPException(status_code=400, detail="问题不能为空")
    
    # 直接调用非流式方法（但我们目前没有实现，可以复用）
    # 简单做法：收集所有chunk拼接
    full_answer = ""
    for chunk in rag_system.query_stream(question):
        full_answer += chunk
    return {"answer": full_answer}

if __name__ == "__main__":
    # 直接运行本文件时启动开发服务器；通过 uvicorn 导入时不会执行。
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
