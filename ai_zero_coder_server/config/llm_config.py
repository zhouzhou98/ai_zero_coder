import os

from langchain_openai import ChatOpenAI

from config.config import llm_model_name, llm_base_url, llm_api_key, llm_temperature, llm_streaming


def get_default_llm():

    return ChatOpenAI(
        model=llm_model_name,
        api_key=llm_api_key,
        base_url=llm_base_url,
        temperature=llm_temperature,
        streaming=llm_streaming,
    )