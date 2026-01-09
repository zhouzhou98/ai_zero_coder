import datetime

from sqlalchemy import Column, BigInteger, Text, Integer, DateTime

from config.mysql_config import Base


class ChatHistoryModel(Base):
    __tablename__ = "zero_code_chat_history"

    id = Column(BigInteger, primary_key=True)
    user_id = Column(BigInteger)
    app_id = Column(BigInteger)
    message = Column(Text)
    message_type = Column(Integer)
    created_at = Column(DateTime, default=datetime.datetime.now)
    updated_at = Column(DateTime, default=datetime.datetime.now, onupdate=datetime.datetime.now)
    data_version = Column(Integer, default=0)

    def __init__(
            self,
            id: int,
            user_id: int,
            app_id: int,
            message: str,
            message_type: int,
            created_at: datetime.datetime = datetime.datetime.now(),
            updated_at: datetime.datetime = datetime.datetime.now(),
            data_version: int = 0
    ):
        self.id = id
        self.user_id = user_id
        self.app_id = app_id
        self.message = message
        self.message_type = message_type
        self.created_at = created_at
        self.updated_at = updated_at
        self.data_version = data_version
