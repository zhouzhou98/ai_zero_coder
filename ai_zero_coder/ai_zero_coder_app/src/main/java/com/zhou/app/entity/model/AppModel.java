package com.zhou.app.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zhou.common.entity.model.base.BaseDataModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 应用
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "zero_code_app")
public class AppModel extends BaseDataModel {


    /**
     * 应用名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 封面url
     */
    @TableField(value = "cover")
    private String cover;

    /**
     * 初始化提示词
     */
    @TableField(value = "init_prompt")
    private String initPrompt;

    /**
     * 0 原生html 1 原生多文件 2 vue 3 react
     */
    @TableField(value = "code_type")
    private Integer codeType;

    /**
     * 部署标识
     */
    @TableField(value = "deploy_sign")
    private String deploySign;

    /**
     * 部署时间
     */
    @TableField(value = "deployed_at")
    private LocalDateTime deployedAt;

    /**
     * 优先级
     */
    @TableField(value = "priority")
    private Integer priority;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private Long userId;

}