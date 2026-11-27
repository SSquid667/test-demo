package com.xingqiu.pojo.domain.Request;

import lombok.Data;

import java.io.Serializable;

/**
 * 修改个人信息的请求
 *
 * 只开放这几个字段：账号、密码、角色、状态都不允许从客户端改。
 * 字段为 null 表示「这次不改」，空串表示「清空」。
 */
@Data
public class UserUpdateRequest implements Serializable {

    /** 昵称 */
    private String userName;

    /** 头像地址 */
    private String avatarUrl;

    /** 性别 0 女 1 男 */
    private Integer gender;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    private static final long serialVersionUID = 1L;
}
