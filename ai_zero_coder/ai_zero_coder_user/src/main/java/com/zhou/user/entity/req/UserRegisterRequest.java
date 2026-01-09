package com.zhou.user.entity.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRegisterRequest {
    @NotNull
    private String username;

    @NotNull
    private String password;

    @NotNull
    private String checkPassword;
}
