package com.zhou.app.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhou.app.entity.model.AppModel;
import com.zhou.app.entity.request.AppQueryRequest;
import com.zhou.app.entity.vo.AppVo;
import com.zhou.app.service.IAppService;
import com.zhou.common.entity.enums.ResultCodeEnums;
import com.zhou.common.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.zhou.common.interceptor.LoginInterceptor.threadLocal;

@Component
public class AppQuery {

    @Autowired
    private IAppService appService;

    public AppVo queryById(long id) {
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(AppModel::getId, id)
                .eq(AppModel::getUserId, threadLocal.get().getUserId())
        ;
        AppModel appModel = appService.getOne(queryWrapper);
        if (appModel == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }
        return AppVo.builder()
                .id(appModel.getId())
                .appName(appModel.getAppName())
                .cover(appModel.getCover())
                .initPrompt(appModel.getInitPrompt())
                .codeGenType(appModel.getCodeType())
                .deployKey(appModel.getDeploySign())
                .deployedTime(appModel.getDeployedAt())
                .priority(appModel.getPriority())
                .userId(appModel.getUserId())
                .createTime(appModel.getCreatedAt())
                .updateTime(appModel.getUpdatedAt())
                .build();
    }

    public IPage<AppVo> queryPage(AppQueryRequest req) {
        Page<AppModel> page = new Page<>(req.getPageNo(), req.getPageSize());
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppModel::getUserId, threadLocal.get().getUserId());
        if (req.getAppName() != null && !req.getAppName().isEmpty()) {
            queryWrapper.like(AppModel::getAppName, req.getAppName());
        }
        if (req.getCodeGenType() != null && !req.getCodeGenType().isEmpty()) {
            queryWrapper.eq(AppModel::getCodeType, req.getCodeGenType());
        }
        if (req.getPriority() != null) {
            queryWrapper.eq(AppModel::getPriority, req.getPriority());
        }
        if (req.getInitPrompt() != null && !req.getInitPrompt().isEmpty()) {
            queryWrapper.like(AppModel::getInitPrompt, req.getInitPrompt());
        }
        // 如有更多字段也可补充
        IPage<AppModel> modelPage = appService.page(page, queryWrapper);
        Page<AppVo> voPage = new Page<>(modelPage.getCurrent(), modelPage.getSize(), modelPage.getTotal());
        voPage.setRecords(
            modelPage.getRecords().stream().map(appModel -> AppVo.builder()
                    .id(appModel.getId())
                    .appName(appModel.getAppName())
                    .cover(appModel.getCover())
                    .initPrompt(appModel.getInitPrompt())
                    .codeGenType(appModel.getCodeType())
                    .deployKey(appModel.getDeploySign())
                    .deployedTime(appModel.getDeployedAt())
                    .priority(appModel.getPriority())
                    .userId(appModel.getUserId())
                    .createTime(appModel.getCreatedAt())
                    .updateTime(appModel.getUpdatedAt())
                    .build())
                .toList()
        );
        return voPage;
    }
}
