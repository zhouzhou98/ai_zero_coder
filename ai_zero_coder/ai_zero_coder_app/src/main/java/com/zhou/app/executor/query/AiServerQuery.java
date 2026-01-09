package com.zhou.app.executor.query;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.common.entity.enums.CodeGenTypeEnums;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import okhttp3.*;

import java.io.IOException;
import java.util.HashMap;

@Component
public class AiServerQuery {

    @Value( "${ai.server.genCodeUrl}")
    private String genCodeUrl;

    public CodeGenTypeEnums getCodeGenType(String initPrompt, Long userId) {
        OkHttpClient client = new OkHttpClient();
        ObjectMapper objectMapper = new ObjectMapper();

        int maxRetries = 3;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                // 构造请求体
                var params = new HashMap<String, Object>();
                params.put("user_id", userId);
                params.put("init_prompt", initPrompt);
                String json = objectMapper.writeValueAsString(params);
                RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

                Request request = new Request.Builder()
                        .url(genCodeUrl)
                        .post(body)
                        .addHeader("Content-Type", "application/json")
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        throw new IOException("服务响应失败: " + response);
                    }
                    String responseStr = response.body().string();
                    JsonNode root = objectMapper.readTree(responseStr);
                    String codeType = root.path("data").asText();
                    return CodeGenTypeEnums.getEnumByValue(codeType);
                }
            } catch (Exception e) {
                lastException = e;
                // 可选：等待一段时间再重试
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ignore) {
                }
            }
        }
        throw new RuntimeException("调用AI服务失败，重试" + maxRetries + "次仍未成功", lastException);
    }
}
