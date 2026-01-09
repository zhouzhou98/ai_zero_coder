import json
import os
import re
from pathlib import Path
from pydantic import BaseModel, Field
from langchain_core.tools import tool
from entity.constant.ai_zero_coder_constant import AiZeroCoderConstant

def strip_code_block_marks(s: str) -> str:
    """
    去除最外层 markdown 代码块包裹，如 ```js ... ```
    """
    s = s.strip()
    m = re.match(r"^```[a-zA-Z0-9]*\s*\n([\s\S]*?)```$", s)
    if m:
        return m.group(1).strip("\n")
    return s

def write_file(
    relative_file_path: str,
    content: str,
    app_id: int
) -> str:

    try:


        if app_id is not None:
            project_dir_name = f"vue_project_{app_id}"
            code_root = AiZeroCoderConstant.get_output_path()
            project_root = Path(code_root) / project_dir_name
            path = project_root / relative_file_path
        else:
            path = Path(relative_file_path)

        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")
        print(f"文件写入: {path}")
        return f"文件创建: {relative_file_path}"
    except Exception as e:
        return f"文件写入失败: {relative_file_path}, 错误: {str(e)}"



@tool("batch_write_files", return_direct=True)
def batch_write_files(batch_content: str, app_id: int) -> str:
    """
    解析批量内容，将每段代码写入对应的实际文件。
    """
    print(f"batch_content:{batch_content}")
    
    # 匹配 ### 序号. 路径（支持多级路径），后面跟随代码块
    pattern = r"^#{2,3} +([^\n]+)\n([\s\S]*?)(?=(?:\n#{2,3} +[^\n]+\n)|\Z)"
    matches = re.findall(pattern, batch_content, re.MULTILINE)

    results = []
    for file_path, content in matches:
        # 规范化文件路径
        file_path = file_path.strip()
        # 去除前后多余空行
        content = strip_code_block_marks(content.rstrip("\n"))
        try:
            if app_id is not None:
                project_dir_name = f"vue_project_{app_id}"
                code_root = AiZeroCoderConstant.get_output_path()
                project_root = Path(code_root) / project_dir_name
                abs_path = project_root / file_path
            else:
                abs_path = Path(file_path)
            abs_path.parent.mkdir(parents=True, exist_ok=True)
            abs_path.write_text(content, encoding="utf-8")

            results.append({
                "desc": f"写入成功: {file_path}",
                "content": content
            })
        except Exception as e:
            results.append(f"写入失败: {file_path}, 错误: {str(e)}")
    return json.dumps(results, ensure_ascii=False)
