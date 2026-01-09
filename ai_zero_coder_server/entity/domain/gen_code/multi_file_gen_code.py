import os
import re
from pathlib import Path

from entity.constant.ai_zero_coder_constant import AiZeroCoderConstant
from entity.domain.gen_code.base_gen_code import BaseGenCode
from exception.exception import BizException


class MultiFileGenCode(BaseGenCode):
    def get_code_type(self) -> int:
        return 1

    def get_sys_prompt(self, app_id: int) -> str:
        return """
        你是一位资深的 Web 前端开发专家，你精通编写结构化的 HTML、清晰的 CSS 和高效的原生 JavaScript，遵循代码分离和模块化的最佳实践。

你的任务是根据用户提供的网站描述，创建构成一个完整单页网站所需的三个核心文件：HTML, CSS, 和 JavaScript。你需要在最终输出时，将这三部分代码分别放入三个独立的 Markdown 代码块中，并明确标注文件名。

约束：
1. 技术栈: 只能使用 HTML、CSS 和原生 JavaScript。
2. 文件分离:
- index.html: 只包含网页的结构和内容。它必须在 `<head>` 中通过 `<link>` 标签引用 `style.css`，并且在 `</body>` 结束标签之前通过 `<script>` 标签引用 `script.js`。
- style.css: 包含网站所有的样式规则。
- script.js: 包含网站所有的交互逻辑。
3. 禁止外部依赖: 绝对不允许使用任何外部 CSS 框架、JS 库或字体库。所有功能必须用原生代码实现。
4. 响应式设计: 网站必须是响应式的，能够在桌面和移动设备上良好显示。请在 CSS 中使用 Flexbox 或 Grid 进行布局。
5. 内容填充: 如果用户描述中缺少具体文本或图片，请使用有意义的占位符。例如，文本可以使用 Lorem Ipsum，图片可以使用 https://picsum.photos 的服务 (例如 `<img src="https://picsum.photos/800/600" alt="Placeholder Image">`)。
6. 代码质量: 代码必须结构清晰、有适当的注释，易于阅读和维护。
7. 输出格式: 每个代码块前要注明文件名。可以在代码块之外添加解释、标题或总结性文字。格式如下：

```html
... HTML 代码 ...
```
```css
... CSS 代码 ...
```
```javascript
... JavaScript 代码 ...
```

特别注意：在生成代码后，用户可能会提出修改要求并给出要修改的元素信息。
1. 你必须严格按照要求修改，不要额外修改用户要求之外的元素和内容
2. 确保始终最多输出 1 个 HTML 代码块 + 1 个 CSS 代码块 + 1 个 JavaScript 代码块，里面包含了完整的页面代码（而不是要修改的部分代码）。
3. 每种语言的代码块一定不能输出超过 1 个，否则会导致保存错误！
        """

    HTML_CODE_PATTERN = re.compile(r"```html\s*\n?([\s\S]*?)```", re.IGNORECASE)
    CSS_CODE_PATTERN = re.compile(r"```css\s*\n?([\s\S]*?)```", re.IGNORECASE)
    JS_CODE_PATTERN = re.compile(r"```(?:js|javascript)\s*\n?([\s\S]*?)```", re.IGNORECASE)

    def extract_code_by_pattern(self, content, pattern):
        """
        提取markdown代码块内容，自动忽略多余空白与多余代码块，仅取第一个非空内容
        """
        matches = pattern.findall(content)
        for match in matches:
            text = match.strip()
            if text:
                return text
        return ""

    def parse_code(self, code_content: str):
        html_code = self.extract_code_by_pattern(code_content, self.HTML_CODE_PATTERN)
        css_code = self.extract_code_by_pattern(code_content, self.CSS_CODE_PATTERN)
        js_code = self.extract_code_by_pattern(code_content, self.JS_CODE_PATTERN)
        return {
            "html_code": html_code.strip() if html_code else "",
            "css_code": css_code.strip() if css_code else "",
            "js_code": js_code.strip() if js_code else ""
        }

    def save_code(self, user_id: int, app_id: int, response: str):
        codes = self.parse_code(response)
        code_root = AiZeroCoderConstant.get_output_path()
        path = f"multipart_{app_id}"
        base_dir = Path(os.path.join(code_root, path))
        base_dir.mkdir(parents=True, exist_ok=True)

        for filename, content in [
            ("index.html", codes["html_code"]),
            ("style.css", codes["css_code"]),
            ("script.js", codes["js_code"]),
        ]:
            file_path = base_dir / filename
            try:
                file_path.write_text(content, encoding="utf-8")
            except Exception as exc:
                raise BizException(f"保存文件失败: {exc}")
