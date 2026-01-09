from config.mysql_config import SessionLocal
from entity.model.chat_hitstory_model import ChatHistoryModel


class ChatHistoryMapper:
    async def save_chat_history(self, chat_history: ChatHistoryModel):
        with SessionLocal() as session:
            try:
                session.add(chat_history)
                session.commit()
            except Exception as e:
                session.rollback()
                raise e