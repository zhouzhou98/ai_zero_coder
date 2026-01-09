from pydantic import BaseModel
from typing import Optional, Any, Literal

"""
json数据返回类
"""
class JsonData(BaseModel):
    code: int=0
    data: Optional[Any]=None
    msg: Optional[str]=None
    type: Literal["stream", "text"] = "stream"

    """
    请求成功方法
    """
    @classmethod
    def success(cls, data: Any = None) -> "JsonData":
        return cls(code=0, data=data, msg="success", type="text")

    """
    请求失败方法
    """
    @classmethod
    def error(cls, msg:str="error", code: int = -1) -> "JsonData":
        return cls(code=code, msg=msg, type="text")

    @classmethod
    def stream_data(cls, data: Any, msg: str = "") -> "JsonData":
        return cls(code=0, data=data, msg=msg, type="stream")
