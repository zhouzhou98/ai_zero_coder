import datetime
import json
import logging

from config.redis_config import redis_client
from entity.constant.ai_zero_coder_constant import AiZeroCoderConstant
from entity.model.chat_hitstory_model import ChatHistoryModel
from mapper.chat_history_mapper import ChatHistoryMapper

from utils.id_generate_utils import IdGeneratorUtils

logger = logging.getLogger(__name__)

class ChatHistoryService:
    def __init__(self):
        self.redis_client = redis_client
        self.chat_history_mapper = ChatHistoryMapper()


    def get_chat_history(self, user_id, app_id):
        key = AiZeroCoderConstant.get_chat_history_key(user_id, app_id)
        value = self.redis_client.get(key)
        if value:
            return json.loads(value)
        return []

    async def save_chat_messages(self, user_id: int, app_id: int, message: str, response: str):

        await self.add_message(user_id, app_id, message, 0)
        await self.add_message(user_id, app_id, response, 1)



    async def add_message(self, user_id: int, app_id: int, message: str, message_type: int):
        user_chat_history = ChatHistoryModel(
            id=IdGeneratorUtils.get_next_id(),
            user_id=user_id,
            app_id=app_id,
            message=message,
            message_type=message_type
        )
        await self.chat_history_mapper.save_chat_history(user_chat_history)

        messages = self.get_chat_history(user_id, app_id)
        messages.append({
            "role": message_type,
            "content": message,
            "timestamp": datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        })
        await self.save_chat_history(user_id, app_id, messages)

    async def save_chat_history(self, user_id, app_id, messages):
        key = AiZeroCoderConstant.get_chat_history_key(user_id, app_id)
        self.redis_client.set(key, json.dumps(messages, ensure_ascii=False))