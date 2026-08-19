import os
from dotenv import load_dotenv
load_dotenv()
class Config:
    # 阿里云DashScope配置
    DASHSCOPE_API_KEY = os.getenv("DASHSCOPE_API_KEY") or os.getenv("OPENAI_API_KEY")    
    # Redis配置
    REDIS_HOST = os.getenv("REDIS_HOST", "192.168.128.100")
    REDIS_PORT = int(os.getenv("REDIS_PORT", 6379))
    REDIS_PASSWORD = os.getenv("REDIS_PASSWORD", "")
    REDIS_INDEX_NAME = os.getenv("REDIS_INDEX_NAME", "crm_knowledge")
    
    # 向量配置 - 使用DashScope的embedding模型
    EMBEDDING_MODEL = "text-embedding-v1"  # 或 text-embedding-v2
    VECTOR_DIMENSION = 1536
    
    # 大模型配置
    LLM_MODEL = "qwen-plus"  # 或 qwen-turbo, qwen-max
    TEMPERATURE = 0.3
    MAX_TOKENS = 1000    
    # 检索配置
    SIMILARITY_THRESHOLD = 0.7
    TOP_K = 3