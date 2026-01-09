package com.zhou.user.web.controller;

import com.zhou.common.entity.dto.ThreadLocalUserDto;
import com.zhou.common.entity.resp.Result;
import com.zhou.user.entity.req.UserLoginRequest;
import com.zhou.user.entity.req.UserRegisterRequest;
import com.zhou.user.entity.vo.UserLoginVo;
import com.zhou.user.executor.cmd.UserCmd;
import com.zhou.user.executor.qry.UserQry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.zhou.common.interceptor.LoginInterceptor.threadLocal;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    @Autowired
    private UserQry userQry;

    @Autowired
    private UserCmd userCmd;

    @PostMapping("/register")
    public Result<String> register(@RequestBody @Validated UserRegisterRequest req) {
        userCmd.register(req.getUsername(), req.getPassword(), req.getCheckPassword());
        return Result.success();
    }

    @PostMapping("/login")
    public Result<UserLoginVo> login(@RequestBody @Validated UserLoginRequest req) {
        var userLoginVo = userQry.login(req.getUsername(), req.getPassword());
        return Result.success(userLoginVo);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        userCmd.logout();
        return Result.success();
    }
}
