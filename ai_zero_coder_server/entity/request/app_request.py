from pydantic import BaseModel

class AppGenCodeTypeRequest(BaseModel):
    user_id: int
    init_prompt: str

class AppGenCodeRequest(BaseModel):
    user_id: int
    app_id: int
    code_type: int
    message: str