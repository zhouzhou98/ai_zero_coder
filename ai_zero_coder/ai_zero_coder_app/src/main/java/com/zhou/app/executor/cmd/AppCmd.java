package com.zhou.app.executor.cmd;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.app.entity.model.AppModel;
import com.zhou.app.entity.model.ChatHistoryModel;
import com.zhou.app.executor.query.AiServerQuery;
import com.zhou.app.service.IAppService;
import com.zhou.app.service.IChatHistoryService;
import com.zhou.common.entity.enums.CodeGenTypeEnums;
import com.zhou.common.entity.enums.MessageTypeEnums;
import com.zhou.common.entity.enums.ResultCodeEnums;
import com.zhou.common.entity.resp.Result;
import com.zhou.common.exception.BizException;
import com.zhou.common.utils.IdGenerateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

import static com.zhou.common.interceptor.LoginInterceptor.threadLocal;

@Component
public class AppCmd {

    @Autowired
    private AiServerQuery aiServerQuery;

    @Autowired
    private IAppService appService;


    public Long add(String initPrompt) {
        CodeGenTypeEnums codeGenType = aiServerQuery.getCodeGenType(initPrompt, threadLocal.get().getUserId());
        if (codeGenType == null) {
            throw new BizException(ResultCodeEnums.CODE_GEN_TYPE_ERROR);
        }
        AppModel app = AppModel.builder()
                .initPrompt(initPrompt)
                .userId(threadLocal.get().getUserId())
                .appName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)))
                .codeType(codeGenType.getCode())
                .build();
        app.setId(IdGenerateUtils.getSnowflakeUtils().nextId());
        appService.save(app);
        return app.getId();
    }

    public void update(Long id, String appName) {
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppModel::getId, id)
                .eq(AppModel::getUserId, threadLocal.get().getUserId());
        AppModel appModel = appService.getOne(queryWrapper);
        if (appModel == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }
        appModel.setAppName(appName);
        appService.updateById(appModel);
    }

    public void delete(Long id) {
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppModel::getId, id)
                .eq(AppModel::getUserId, threadLocal.get().getUserId());
        AppModel appModel = appService.getOne(queryWrapper);
        if (appModel == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }
        appService.removeById(appModel);
    }

    public Flux<Result<String>> genCode(Long appId, String message, Long userId) {
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppModel::getId, appId)
                .eq(AppModel::getUserId, userId);
        AppModel appModel = appService.getOne(queryWrapper);
        if (appModel == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }
        
        // 获取生成类型
        Integer codeType = appModel.getCodeType();

        // 构造请求体
        Map<String, Object> params = new HashMap<>();
        params.put("user_id", userId);
        params.put("app_id", appId);
        params.put("code_type", codeType);
        params.put("message", message);

        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8000")
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        return webClient.post()
                .uri("/api/v1/app/chat_gen_code")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(params)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Result<String>>() {});
    }
}
