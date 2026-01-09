package com.zhou.common.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;

import com.zhou.common.utils.IdGenerateUtils;
import org.springframework.stereotype.Component;

@Component
public class CustomIdGenerator implements IdentifierGenerator {

    @Override
    public Long nextId(Object entity) {
        return IdGenerateUtils.getSnowflakeUtils().nextId();
    }
}
