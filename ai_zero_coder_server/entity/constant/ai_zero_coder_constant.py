import os


class AiZeroCoderConstant:
    @classmethod
    def get_chat_history_key(cls, user_id: int, app_id: int):
        return f"ai_zero_coder:chat_history:{user_id}:{app_id}"

    @classmethod
    def get_summary_key(cls, user_id: int, app_id: int):
        return f"ai_zero_coder:chat_summary:{user_id}:{app_id}"

    @classmethod
    def get_output_path(cls):
        return os.path.join(os.getcwd(), "tmp", "code_output")