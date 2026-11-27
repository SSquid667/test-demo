package com.xingqiu.pojo.domain;

import lombok.Data;
import java.util.Date;

/**
 * 用户返回DTO，给前端展示，不返回密码
 */
@Data
public class UserDTO {
    private Long id;
    /** 用户昵称 */
    private String userName;
    /** 用户账号 */
    private String userAccount;
    /** 头像 */
    private String avatarUrl;
    /** 性别 */
    private Integer gender;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 用户状态 0正常 */
    private Integer userStatus;
    /** 用户角色 0普通用户 1管理员 */
    private Integer userRole;
    /** 星球编号 */
    private String planetCode;
    /** 创建时间 */
    private Date creatTime;
    /** 更新时间 */
    private Date updateTime;
}
