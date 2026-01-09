import logging
import os
import sys

from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError

from exception.exception import biz_exception_handler
from starlette.exceptions import HTTPException as StarletteHTTPException

from router import app_router

os.environ['PYTHONIOENCODING'] = 'utf-8'

# 设置控制台输出编码
if hasattr(sys.stdout, 'reconfigure'):
    sys.stdout.reconfigure(encoding='utf-8')
if hasattr(sys.stderr, 'reconfigure'):
    sys.stderr.reconfigure(encoding='utf-8')

app = FastAPI(
    title = "ai零代码服务",
    description = "ai零代码服务",
    version = "1.0.0"
)

# 日志配置
logging.basicConfig(
    handlers=[
        logging.FileHandler("./app.log", encoding='utf-8'),
        logging.StreamHandler(sys.stdout)
    ],
    level= logging.INFO,
    format="%(asctime)s | %(levelname)s | %(filename)s:%(lineno)d | %(funcName)s | %(process)d | %(threadName)s | %(name)s | %(message)s",
    datefmt= "%Y-%m-%d %H:%M:%S"
)
logging.info("AI智能体中心API服务启动")

# 全局异常处理
app.add_exception_handler(RequestValidationError, biz_exception_handler)
app.add_exception_handler(StarletteHTTPException, biz_exception_handler)
app.add_exception_handler(Exception, biz_exception_handler)

app.include_router(app_router.router)

@app.get("/")
async def root():
    return {"message": "Hello World"}


@app.get("/hello/{name}")
async def say_hello(name: str):
    return {"message": f"Hello {name}"}
