import asyncio
from typing import List

from langchain_classic.agents import create_openai_functions_agent, AgentExecutor, create_tool_calling_agent, \
    create_react_agent
from langchain_openai import ChatOpenAI
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.tools import Tool, BaseTool

from config.llm_config import get_default_llm
from tools.chat_tools import write_file, batch_write_files


def create_gen_code_agent(tools: List[BaseTool], system_prompt: str):

    prompt = ChatPromptTemplate.from_messages([
        ("system", system_prompt),
        ("system", "以下是之前的对话摘要：{summary}"),
        ("human", "{input}"),
        MessagesPlaceholder(variable_name="agent_scratchpad")
    ], template_format="jinja2")

    llm = get_default_llm()
    agent = create_tool_calling_agent(llm, tools, prompt)
    return AgentExecutor(
        agent=agent,
        tools=tools,
        max_iterations=25,
        handle_parsing_errors=True,
        verbose=True,
    )

