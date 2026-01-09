package com.zhou.common.entity.enums;

import lombok.Getter;

@Getter
public enum MessageTypeEnums {

    USER(0),
    SYSTEM(1)
    ;

    private Integer code;

    MessageTypeEnums(Integer code) {
        this.code = code;
    }
}
