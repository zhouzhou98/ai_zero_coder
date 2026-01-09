package com.zhou.app.entity.request;

import lombok.Data;

@Data
public class AppAddRequest {
    /**
     * 应用初始化的 prompt
     */
    private String initPrompt;
}
