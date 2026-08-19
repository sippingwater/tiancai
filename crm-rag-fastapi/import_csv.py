import pandas as pd
from langchain_community.vectorstores import Redis
from langchain.schema import Document
import redis
from config import Config
import logging
import time

logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

# 验证redis包是否可导入
try:
    import redis
    logger.info("✅ redis package imported successfully")
except ImportError as e:
    logger.error(f"❌ redis package import failed: {e}")
    logger.error("Please run: pip install redis==4.6.0")
    exit(1)

class CRMVectorStore:
    def __init__(self):
        from langchain_dashscope import DashScopeEmbeddings
        self.embeddings = DashScopeEmbeddings(
            model=Config.EMBEDDING_MODEL,
            dashscope_api_key=Config.DASHSCOPE_API_KEY
        )
        
        self.redis_url = f"redis://{Config.REDIS_HOST}:{Config.REDIS_PORT}"
        if Config.REDIS_PASSWORD:
            self.redis_url = f"redis://:{Config.REDIS_PASSWORD}@{Config.REDIS_HOST}:{Config.REDIS_PORT}"
        
        # 测试Redis连接
        try:
            r = redis.Redis(
                host=Config.REDIS_HOST,
                port=Config.REDIS_PORT,
                password=Config.REDIS_PASSWORD,
                decode_responses=True,
                socket_timeout=5
            )
            r.ping()
            logger.info("✅ Redis connection successful")
        except Exception as e:
            logger.error(f"❌ Redis connection failed: {e}")
            logger.error("Please make sure Redis Stack is running: docker run -d --name redis-stack -p 6379:6379 -p 8001:8001 redis/redis-stack:latest")
            raise
    
    def load_csv_data(self, csv_path):
        df = pd.read_csv(csv_path)
        logger.info(f"Loaded {len(df)} records")
        return df
    
    def create_documents(self, df):
        documents = []
        for idx, row in df.iterrows():
            question = row.get('问题', '')
            answer = row.get('回答', '')
            content = f"问题: {question}\n回答: {answer}"
            metadata = {"id": str(idx), "question": question, "answer": answer}
            doc = Document(page_content=content, metadata=metadata)
            documents.append(doc)
        logger.info(f"Created {len(documents)} documents")
        return documents
    
    def ingest_to_redis(self, documents):
        try:
            
            # 直接实例化 Redis 存储
            vector_store = Redis(
                embedding=self.embeddings,
                redis_url=self.redis_url,
                index_name=Config.REDIS_INDEX_NAME
            )
            # 分批添加
            batch_size = 10
            total = len(documents)
            for i in range(0, total, batch_size):
                batch = documents[i:i+batch_size]
                logger.info(f"Processing batch {i//batch_size + 1}/{(total + batch_size - 1)//batch_size}")
                vector_store.add_documents(batch)
                if i + batch_size < total:
                    time.sleep(1)
            
            logger.info(f"✅ Successfully ingested {total} documents")
            return vector_store
        except Exception as e:
            logger.error(f"Error ingesting: {str(e)}")
            raise 
   
    
    def delete_existing_index(self):
        try:
            r = redis.Redis(
                host=Config.REDIS_HOST,
                port=Config.REDIS_PORT,
                password=Config.REDIS_PASSWORD,
                decode_responses=True,
                socket_timeout=10
            )
            # 检查索引是否存在
            try:
                r.execute_command("FT.INFO", Config.REDIS_INDEX_NAME)
                r.execute_command("FT.DROPINDEX", Config.REDIS_INDEX_NAME, "DD")
                logger.info(f"Deleted index: {Config.REDIS_INDEX_NAME}")
            except redis.exceptions.ResponseError as e:
                if "Unknown Index name" in str(e):
                    logger.info(f"Index {Config.REDIS_INDEX_NAME} does not exist")
                else:
                    logger.warning(f"Error deleting index: {str(e)}")
        except Exception as e:
            logger.warning(f"Error checking/deleting index: {str(e)}")
    
    def ingest_csv(self, csv_path):
        df = self.load_csv_data(csv_path)
        documents = self.create_documents(df)
        return self.ingest_to_redis(documents)

def main():
    import os
    csv_path = "data\CRM_QA.csv"
    if not os.path.exists(csv_path):
        logger.error(f"File not found: {csv_path}")
        return
    
    # 测试DashScope
    from langchain_dashscope import DashScopeEmbeddings
    logger.info("Testing API connection...")
    try:
        test_emb = DashScopeEmbeddings(model=Config.EMBEDDING_MODEL, dashscope_api_key=Config.DASHSCOPE_API_KEY)
        test_emb.embed_query("测试")
        logger.info("✅ API connection successful")
    except Exception as e:
        logger.error(f"❌ API connection failed: {str(e)}")
        return
    
    store = CRMVectorStore()
    try:
        vector_store = store.ingest_csv(csv_path)
        logger.info("✅ Data ingestion completed!")
        # 测试查询
        # test_q = "怎么新增客户信息？"
        # results = vector_store.similarity_search_with_score(test_q, k=2)
        # for doc, score in results:
        #     similarity = 1 - score
        #     logger.info(f"Similarity: {similarity:.4f} - {doc.metadata.get('question', '')[:30]}")
    except Exception as e:
        logger.error(f"Error: {str(e)}")

if __name__ == "__main__":
    main()