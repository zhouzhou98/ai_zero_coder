package com.zhou.user.entity.model;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zhou.common.entity.model.base.BaseDataModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 用户表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "zero_code_user")
public class UserModel extends BaseDataModel {

    /**
     * 用户名
     */
    @TableField(value = "username")
    private String username;

    /**
     * 密码
     */
    @TableField(value = "`password`")
    private String password;

    /**
     * 用户角色 0 普通用户 1 管理者
     */
    @TableField(value = "user_role")
    private Integer userRole;

}