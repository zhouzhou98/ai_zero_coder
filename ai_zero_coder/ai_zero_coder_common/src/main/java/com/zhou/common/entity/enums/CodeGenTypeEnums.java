package com.zhou.common.entity.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

@Getter
public enum CodeGenTypeEnums {

    HTML(0, "HTML"),
    MULTI_FILE(1, "MULTI_FILE"),
    VUE_PROJECT(2, "VUE_PROJECT")
    ;

    private final Integer code;
    private final String type;
    CodeGenTypeEnums(Integer code, String type) {
        this.code = code;
        this.type = type;
    }

    public static CodeGenTypeEnums getEnumByValue(String value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (CodeGenTypeEnums anEnum : CodeGenTypeEnums.values()) {
            if (anEnum.type.equals(value)) {
                return anEnum;
            }
        }

        for (CodeGenTypeEnums anEnum : CodeGenTypeEnums.values()) {
            if (value.contains(anEnum.type)) {
                return anEnum;
            }
        }
        return null;
    }
}
