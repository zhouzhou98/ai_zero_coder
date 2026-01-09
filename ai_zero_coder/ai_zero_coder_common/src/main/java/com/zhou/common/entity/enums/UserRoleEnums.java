package com.zhou.common.entity.enums;

import lombok.Getter;

@Getter
public enum UserRoleEnums {
    NORMAL(0),
    ADMIN(1);

    private Integer role;

    UserRoleEnums(Integer role) {
        this.role = role;
    }

    public static UserRoleEnums getEnumByValue(Integer role) {
        for (UserRoleEnums value : UserRoleEnums.values()) {
            if (value.getRole().equals(role)) {
                return value;
            }
        }
        return null;
    }
}
