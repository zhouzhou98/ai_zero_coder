package com.zhou.user.executor.qry;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.common.entity.constants.AiZeroCoderConstant;
import com.zhou.common.entity.enums.ResultCodeEnums;
import com.zhou.common.exception.BizException;
import com.zhou.common.utils.JwtUtils;
import com.zhou.common.utils.Md5Utils;
import com.zhou.user.entity.model.UserModel;
import com.zhou.user.entity.vo.UserLoginVo;
import com.zhou.user.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserQry {

    @Autowired
    private IUserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public UserLoginVo login(String username, String password) {
        String md5Pad = Md5Utils.encryptPassword(password);

        // 获取用户
        LambdaQueryWrapper<UserModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(UserModel::getUsername, username)
                .eq(UserModel::getPassword, md5Pad);
        UserModel userModel = userService.getOne(queryWrapper);
        if (userModel == null) {
            throw new BizException(ResultCodeEnums.USER_OR_PAD_ERROR);
        }

        String token = JwtUtils.generateToken(userModel.getId(), userModel.getPassword(), userModel.getUserRole());
        if (token == null) {
            throw new BizException(ResultCodeEnums.TOKEN_GEN_ERROR);
        }
        redisTemplate.opsForValue().set(String.format(AiZeroCoderConstant.USER_LOGIN_KEY, userModel.getId()), token);
        return UserLoginVo.builder()
                .userId(userModel.getId().toString())
                .username(username)
                .token(token)
                .build()
                ;
    }
}
