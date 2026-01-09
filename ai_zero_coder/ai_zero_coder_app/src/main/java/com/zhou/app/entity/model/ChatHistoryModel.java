package com.zhou.app.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zhou.common.entity.model.base.BaseDataModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "zero_code_chat_history")
public class ChatHistoryModel extends BaseDataModel {
    /**
     * 消息
     */
    @TableField(value = "message")
    private String message;

    /**
     * 0 user 1 ai
     */
    @TableField(value = "message_type")
    private Integer messageType;

    /**
     * 应用id
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private Long userId;

}