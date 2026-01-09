package com.zhou.user.executor.cmd;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.common.entity.constants.AiZeroCoderConstant;
import com.zhou.common.entity.dto.ThreadLocalUserDto;
import com.zhou.common.entity.enums.ResultCodeEnums;
import com.zhou.common.entity.enums.UserRoleEnums;
import com.zhou.common.exception.BizException;
import com.zhou.common.utils.Md5Utils;
import com.zhou.user.entity.model.UserModel;
import com.zhou.user.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import static com.zhou.common.interceptor.LoginInterceptor.threadLocal;

@Component
public class UserCmd {

    @Autowired
    private IUserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void register(String username, String password, String checkPassword) {
        // 判断账户是否存在
        LambdaQueryWrapper<UserModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserModel::getUsername, username);
        if (userService.count(queryWrapper) > 0) {
            throw new BizException(ResultCodeEnums.USERNAME_REPEAT);
        }

        // 判断两次输入的密码是否一致
        if (!password.equals(checkPassword)) {
            throw new BizException(ResultCodeEnums.TWO_PASSWORD_ERROR);
        }

        // md5加密
        String md5Pad = Md5Utils.encryptPassword(password);
        UserModel userModel = UserModel.builder()
                .userRole(UserRoleEnums.NORMAL.getRole())
                .password(md5Pad)
                .username(username)
                .build();
        userService.save(userModel);

    }

    public void logout() {
        ThreadLocalUserDto threadLocalUserDto = threadLocal.get();
        String loginKey = String.format(AiZeroCoderConstant.USER_LOGIN_KEY, threadLocalUserDto.getUserId());
        redisTemplate.delete(loginKey);

    }
}
