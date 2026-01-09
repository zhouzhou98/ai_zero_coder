from agent.gen_code_agent import create_gen_code_agent


class BaseGenCode():

    def get_code_type(self) -> int:
        pass

    def get_sys_prompt(self, app_id: int) -> str:
        pass

    def create_agent(self, app_id: int):
        """
        子类可按需使用 app_id，例如生成特定提示或上下文
        """
        return create_gen_code_agent([], self.get_sys_prompt(app_id))

    def save_code(self, user_id: int, app_id: int, response: str):
        pass