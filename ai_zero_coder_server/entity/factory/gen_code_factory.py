import logging
from typing import Dict, Type

from entity.domain.gen_code.base_gen_code import BaseGenCode
from entity.domain.gen_code.html_gen_code import HtmlGenCode
from entity.domain.gen_code.multi_file_gen_code import MultiFileGenCode
from entity.domain.gen_code.vue_project_gen_code import VueProjectGenCode
from exception.exception import BizException

logger = logging.getLogger(__name__)
class GenCodeFactory():
    _map: Dict[int, Type[BaseGenCode]] = {
        0: HtmlGenCode,
        1: MultiFileGenCode,
        2: VueProjectGenCode
    }

    @classmethod
    def build_gen_code(cls, code_type: int) -> BaseGenCode:
        a_class = cls._map.get(code_type)
        if a_class is None:
            raise BizException(f"代码类型失败：{code_type}")
        return a_class()
