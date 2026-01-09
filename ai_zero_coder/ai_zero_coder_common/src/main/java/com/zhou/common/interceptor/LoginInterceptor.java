package com.zhou.common.interceptor;

import com.nimbusds.jwt.JWTClaimsSet;
import com.zhou.common.entity.constants.AiZeroCoderConstant;
import com.zhou.common.entity.dto.ThreadLocalUserDto;
import com.zhou.common.entity.enums.ResultCodeEnums;
import com.zhou.common.exception.BizException;
import com.zhou.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Optional;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {
    public static ThreadLocal<ThreadLocalUserDto> threadLocal = new ThreadLocal<>();

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        var accessToken = request.getHeader("token");
        if (StringUtils.isBlank(accessToken)) {
            throw new BizException(ResultCodeEnums.TOKEN_MISS_ERROR);
        }

        var threadLocalUserDtoBuilder = Optional.ofNullable(JwtUtils.checkLoginJWT(accessToken)).map(
                it -> ThreadLocalUserDto.builder()
                        .userId((Long) it.getClaim("userId"))
                        .role(Integer.valueOf(it.getClaim("role").toString()))
                        .username(it.getClaim("username").toString())
                        .build()
        ).orElseThrow(() -> new BizException(ResultCodeEnums.TOKEN_PARAM_ERROR));

        String loginKey = String.format(AiZeroCoderConstant.USER_LOGIN_KEY, threadLocalUserDtoBuilder.getUserId());

        Boolean exists = redisTemplate.hasKey(loginKey);
        if (exists == null || !exists) {
            throw new BizException(ResultCodeEnums.USER_NOT_LOGIN); // 请自定义错误码
        }
        threadLocal.set(threadLocalUserDtoBuilder);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        threadLocal.remove();
    }
}
