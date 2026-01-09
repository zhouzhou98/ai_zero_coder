package com.zhou.app.entity.request;

import lombok.Data;

@Data
public class AppUpdateRequest {
    /**
     * id
     */
    private Long id;

    /**
     * 应用名称
     */
    private String appName;
}
