import asyncio
import inspect
import json
import logging
from typing import AsyncIterator

from agent.gen_code_type_agent import create_agent
from entity.domain.gen_code.base_gen_code import BaseGenCode
from entity.factory.gen_code_factory import GenCodeFactory
from entity.resp.json_response import JsonData
from exception.exception import BizException
from service.app_service import AppService
from service.chat_history_service import ChatHistoryService

logger = logging.getLogger(__name__)

class AppCmd:

    def __init__(self):
        self.app_service = AppService()
        self.chat_history_service = ChatHistoryService()

    async def gen_code_type(self, user_id: int, init_prompt: str) -> str:
        agent = create_agent()
        response = await agent.ainvoke({"input": init_prompt})

        if 'output' in response:
            output = response['output']
            logger.info(f"模型返回：{output}")
            if not output:
                raise BizException("模型未返回任何内容")
            return output.strip()  # 去除首尾空白字符
        else:
            raise BizException("数据请求失败")

    async def chat_gen_code(self, user_id: int, app_id: int, code_type: int, message: str) -> AsyncIterator:
        gen_code_model = GenCodeFactory.build_gen_code(code_type)
        summary = await self.app_service.gen_code_summary(user_id, app_id)
        agent_executor = gen_code_model.create_agent(app_id=app_id)

        new_message = f"该任务的应用id为{app_id}, {message}"

        code_type = gen_code_model.get_code_type()
        if code_type in [0, 1]:
            current_chunk = ""
            async for chunk in agent_executor.astream({"input": new_message, "summary": summary}):
                logger.info(f"chunk结果: {chunk}")
                if 'output' in chunk:
                    response = chunk['output']

                    await self.chat_history_service.save_chat_messages(user_id, app_id, new_message, response)
                    gen_code_model.save_code(user_id, app_id, response)

                    for token in response:
                        current_chunk += token
                        if token in ["。", "？", "！", "；", "，"] or len(current_chunk) >= 10:
                            response = JsonData.stream_data(current_chunk)
                            yield f"data:{response.model_dump_json()}\n\n"
                            current_chunk = ""
                            await asyncio.sleep(0.01)
                    if current_chunk:
                        response = JsonData.stream_data(current_chunk)
                        yield f"data:{response.model_dump_json()}\n\n"
                    yield "data:[DONE]\n\n"
        elif code_type == 2:
            async for chunk in agent_executor.astream({"input": new_message, "summary": summary}):
                logging.info(f"chunk结果: {chunk}")
                # 判断actions型：大概率为agent/1.txt类型
                if isinstance(chunk, dict) and 'output' in chunk:
                    response = chunk['output']
                    # agent/2.txt, output为json字符串表示的文件写结果
                    try:
                        # results = json.loads(response)
                        # # 判断为文件写入结果的json数组
                        # if isinstance(results, list) and all('desc' in r and 'content' in r for r in results):
                        #     for file_info in results:
                        #         # 逐个文件name和内容流式输出
                        #         yield f"{json.dumps({'desc': file_info['desc'], 'content': file_info['content']}, ensure_ascii=False)}\n\n"
                        #         await asyncio.sleep(0.01)

                        yield f"data:{response}\n\n"

                        await asyncio.sleep(0.01)

                        yield "data:[DONE]\n\n"


                        await self.chat_history_service.save_chat_messages(user_id, app_id, new_message, response)
                        gen_code_model.save_code(user_id, app_id, response)
                    except Exception:
                        # output无法json解析，按普通文本原样输出
                        yield f"data: {response}\n\n"
                        await asyncio.sleep(0.01)
                # 调用工具流提示
                elif isinstance(chunk, dict) and 'steps' in chunk:
                    yield "data: [调用工具]\n\n"
                    await asyncio.sleep(0.01)





    async def vue_project_gen_stream(
        self,
        agent,
        user_id: int,
        app_id: int,
        message: str,
        summary: str,
        base_gen_code: "BaseGenCode"
    ):
        """
        Vue3项目特殊：流式产出标准结构化事件
        包含：AI消息(tool: None)、工具请求、工具执行结果
        """
        try:
            new_message = f"该任务的应用id为{app_id}, {message}"
            async for chunk in agent.astream({"input": new_message, "summary": summary}):
                logger.info(f"chunk结果: {chunk}")

                # 普通AI响应 (AI_RESPONSE)
                if 'output' in chunk:
                    info = {
                        "type": "ai_response",
                        "data": {"text": chunk['output']}
                    }
                    yield info
            # end_info = {"type": "done", "desc": "Vue项目全部文件已生成", "app_id": app_id}
            # yield end_info
            base_gen_code.save_code(user_id, app_id, "done_vue")
        except Exception as e:
            logger.error(f"vue_project_gen_stream error: {e}")
            error_info = {"type": "error", "msg": str(e)}
            yield error_info

