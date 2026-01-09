package com.zhou.user.web.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author :suyuzhou
 * @date :20250717
 * @description 健康检查
 */
@Tag(name = "健康检查", description = "健康检查相关接口")
@RestController
public class HealthController {
    @Operation(summary = "健康检查接口", description = "用于服务健康检查", tags = {"健康检查"})
    @GetMapping("health")
    public String health() {
        return "ok";
    }
}
