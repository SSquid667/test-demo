package com.xingqiu.pojo.domain;
import lombok.Data;

/**
 * 用户分页查询条件对象
 * 接收前端GET查询参数
 */
@Data
public class UserQuery {
    /**
     * 用户账号（模糊查询）
     */
    private String userAccount;

    /**
     * 用户昵称（模糊查询）
     */
    private String userName;

    /**
     * 星球编号（模糊查询）
     */
    private String planetCode;

    /**
     * 用户角色 0普通用户 1管理员（精确匹配）
     */
    private Integer userRole;

    /**
     * 用户账号状态 0正常（精确匹配）
     */
    private Integer userStatus;

    /**
     * 手机号（模糊查询）
     */
    private String phone;

    /**
     * 邮箱（模糊查询）
     */
    private String email;
}