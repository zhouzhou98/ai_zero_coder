import logging

from fastapi import APIRouter, Depends
from starlette.responses import StreamingResponse

from entity.request.app_request import AppGenCodeTypeRequest, AppGenCodeRequest
from entity.resp.json_response import JsonData
from executor.cmd.app_cmd import AppCmd

router = APIRouter(
    prefix="/api/v1/app",
    tags=["app查询"]
)
logger = logging.getLogger(__name__)

"""
生成代码类型
"""
@router.post("/gen_code_type")
async def gen_code_type(request: AppGenCodeTypeRequest, app_cmd: AppCmd = Depends(AppCmd)) -> JsonData:
    user_id = request.user_id
    init_prompt = request.init_prompt
    code_type = await app_cmd.gen_code_type(user_id, init_prompt)
    return JsonData.success(code_type)

@router.post("/chat_gen_code", response_model=JsonData)
async def chat_gen_code(request: AppGenCodeRequest, app_cmd: AppCmd = Depends(AppCmd)):
    return StreamingResponse(
        app_cmd.chat_gen_code(request.user_id, request.app_id, request.code_type, request.message),
        media_type="text/event-stream; charset=utf-8"
    )