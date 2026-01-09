from enum import Enum

"""
请求结果状态码
"""
class ResultCodeEnum(Enum):
    # 3000 - 4000 oss异常
    OSS_REQ_ERROR_CODE = (3001, "oss请求异常")

    # 4000 - 5000 批次异常
    BATCH_EXIST_NOT_DEAL_WITH = (4001, "批次已存在未处理数据")
    BATCH_EXIST_DEAL_WITH = (4002, "批次正在处理数据")

    # 5000 - 6000 asin数据异常
    NON_COMMENT_ASIN = (5001, "无评论的asin: %s")

    def __init__(self, code, msg):
        self.code = code
        self.msg = msg

