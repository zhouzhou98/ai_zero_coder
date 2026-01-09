import json
import logging

from config.llm_config import get_default_llm
from config.redis_config import redis_client
from entity.constant.ai_zero_coder_constant import AiZeroCoderConstant
from service.chat_history_service import ChatHistoryService

logger = logging.getLogger(__name__)

class AppService:
    def __init__(self):
        self.redis_client = redis_client
        self.llm = get_default_llm()
        self.chat_history_service = ChatHistoryService()

    async def gen_code_summary(self, user_id: int, app_id: int) -> str:
        try:
            messages = self.chat_history_service.get_chat_history(user_id, app_id)
            if not messages:
                return ""
            prompt = f"""请根据以下对话历史生成一个简洁的核心概要，突出主要话题和关键信息：
            {json.dumps(messages, ensure_ascii=False, indent=2)}
            摘要要求：
            1.突出对话的主要话题和关键信息
            2.使用第三人称描述，提取重要数据/时间节点/待办事项
            3.保留原始对话中的重要的细节
            4.确保包含最新的对话内容
            5.生成的摘要要尽可能简洁明了
            """
            response = await self.llm.ainvoke(prompt)
            new_summary = response.content
            print(new_summary)

            summary_key = AiZeroCoderConstant.get_summary_key(user_id, app_id)

            old_summary = self.redis_client.get(summary_key)

            if old_summary:
                merge_prompt = f"""请将以下两个摘要合并成一个新的摘要：
                旧摘要：{old_summary}
                新摘要：{new_summary}
                合并要求：
                1.保留两个摘要中的重要信息
                2.突出对话的主要话题和关键信息
                3.使用第三人称描述，提取重要数据/时间节点/待办事项
                4.保留原始对话中的重要细节
                5.确保包含最新的对话内容
                6.生成的摘要要尽可能简洁明了
                """
                merge_response = await self.llm.ainvoke(merge_prompt)
                final_summary = merge_response.content
            else:
                final_summary = new_summary

            self.redis_client.set(summary_key, final_summary)
            return final_summary

        except Exception as e:
            logger.error(f"generate_summary error: {e}")
            return ""



    