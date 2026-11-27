package com.xingqiu.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingqiu.pojo.domain.Request.UserUpdatePasswordRequest;
import com.xingqiu.pojo.domain.Request.UserUpdateRequest;
import com.xingqiu.pojo.domain.UserDTO;
import com.xingqiu.pojo.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xingqiu.pojo.domain.UserQuery;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author Lenovo
 * @description 针对表【user(用户表)】的数据库操作Service
 * @createDate 2026-09-20 20:02:39
 */
@Service
public interface UserService extends IService<User> {
    //IService 是 MyBatis-Plus 提供的一个通用 Service 层接口，
    // 它封装了常见的 CRUD 操作，包括插入、删除、查询和分页等。
    // 通过继承 IService 接口，可以快速实现对数据库的基本操作，同时保持代码的简洁性和可维护性。

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验码
     * @return 新用户id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword,String planetCode);

    /**
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @return 基本用户信息（已脱敏）
     */
    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 模糊查询
     * @param userAccount 账号关键字，为空则查全部
     * @return 脱敏后的用户列表
     */
    List<UserDTO> find(String userAccount);

    /**
     * 用户脱敏
     * @param originUser 原始用户信息
     * @return
     */
    User getsafetyUser(User originUser);

    /**
     * 分页查询
     * @param page 分页参数
     * @param query 查询条件
     * @return
     */
    IPage<UserDTO> getUserPage(Page<User> page, UserQuery query);

    /**
     * 用户修改密码
     * @param req 包含旧密码，新密码，校验密码（以及版本号）
     * @param loginUser 登录的用户
     * @return
     */
    boolean updatePassword(UserUpdatePasswordRequest req, User loginUser);

    /**
     * 修改自己的基本信息（昵称、头像、性别、手机号、邮箱）
     *
     * @param req       只包含允许修改的字段
     * @param loginUser 当前登录用户，id 以 session 里的为准，不信任请求体
     * @return 是否更新成功
     */
    boolean updateUserInfo(UserUpdateRequest req, User loginUser);

    /**
     * 上传并更新头像
     *
     * @param file      图片文件，只接受 JPG/PNG/GIF/WEBP，不超过 2MB
     * @param loginUser 当前登录用户
     * @return 更新后的用户（含新的 avatarUrl）
     */
    User updateAvatar(MultipartFile file, User loginUser);

    User getLoginUser(HttpServletRequest request);

    /**
     * 用户注销
     * @param request
     * @return
     */
    int userLogout(HttpServletRequest request);
}


