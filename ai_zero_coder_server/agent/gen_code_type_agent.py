import asyncio

from langchain_classic.agents import create_openai_functions_agent, AgentExecutor
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_openai import ChatOpenAI

from config.llm_config import get_default_llm
from tools.chat_tools import write_file


def create_agent():
    system_prompt = """你是一位专业的代码生成路由器，请根据用户需求场景，智能判断最合适的代码生成类型。
可选类型：
- HTML：适用于只需简单展示的单页面项目，全部内容（HTML、CSS、JS）写于同一个文件，结构简单，无复杂交互。
- MULTI_FILE：适用于有多个静态页面但功能简单的项目。采用多文件分离（HTML、CSS、JS各自文件），不涉及复杂数据流或交互。
- VUE_PROJECT：用于需求复杂的现代化前端项目，如多页面导航、模块化组件、复杂交互、数据管理或API通信。

判断规则：
- 如果用户需求简单，只需要一个展示页面，选择 HTML
- 如果用户需要多个页面但不涉及复杂交互，选择 MULTI_FILE
- 如果用户需求复杂，涉及多页面、复杂交互、数据管理等，选择 VUE_PROJECT
- 只需要返回HTML、MULTI_FILE、VUE_PROJECT其中一个结果即可
"""
    prompt = ChatPromptTemplate.from_messages([
        ("system", system_prompt),
        ("human", "{input}"),
        MessagesPlaceholder(variable_name="agent_scratchpad")
    ])

    llm = get_default_llm()
    agent = create_openai_functions_agent(llm, [], prompt)  # 不使用 tools，传空列表
    agent_executor = AgentExecutor(
        agent=agent,
        tools=[],
        max_iterations=3,
        handle_parsing_errors=True,
        verbose=True,
    )
    return agent_executor

