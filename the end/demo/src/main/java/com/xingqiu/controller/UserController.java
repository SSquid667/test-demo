package com.xingqiu.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingqiu.annotation.AuthCheck;
import com.xingqiu.common.BaseResponse;
import com.xingqiu.common.ResultUtils;
import com.xingqiu.pojo.domain.Exception.BusinessException;
import com.xingqiu.pojo.domain.Exception.ErrorCode;
import com.xingqiu.pojo.domain.Request.DeleteUserRequest;
import com.xingqiu.pojo.domain.Request.UserUpdatePasswordRequest;
import com.xingqiu.pojo.domain.Request.UserUpdateRequest;
import com.xingqiu.pojo.domain.UserDTO;
import com.xingqiu.pojo.domain.Request.UserLoginRequest;
import com.xingqiu.pojo.domain.Request.UserRegisterRequest;
import com.xingqiu.pojo.domain.User;
import com.xingqiu.pojo.domain.UserQuery;
import com.xingqiu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.xingqiu.constant.UserConstant.ADMIN_ROLE;
@Slf4j
@RestController//底层ResponseBody，将返回的user对象转为json字符串返回给前端
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户
     */
    @GetMapping("/current")
    public BaseResponse<User> getCurrentUser(HttpServletRequest request) {
        // getLoginUser：未登录 401；用户被删/封禁也会抛异常
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getsafetyUser(loginUser));
    }

    @PostMapping("/register")
    public BaseResponse<Long> doRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        if (userRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        String planetCode = userRegisterRequest.getPlanetCode();
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, planetCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号、密码、星球编号都不能为空");
        }
        long result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        if (result <= 0) {
            // userRegister 内部返回 -1：账号重复、星球编号重复、格式不合法都走这里
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "注册失败：账号或星球编号可能已存在");
        }
        return ResultUtils.success(result);
    }

    /**
     * 登录接口本身，不需要登录态！所以这个接口上**没有加 @AuthCheck**，不需要拦截器校验登录
     * @param userLoginRequest
     * @param request
     * @return
     */
    @PostMapping("/login")
    public BaseResponse<User> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        if (userLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号和密码不能为空");
        }
        User user = userService.userLogin(userAccount, userPassword, request);
        if (user == null) {
            // 登录失败不再返回空响应体，前端能直接拿到错误原因
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号或密码错误");
        }
        return ResultUtils.success(user);
    }
    @AuthCheck
    @GetMapping("/find")
    public BaseResponse<List<UserDTO>> find(String userAccount) {
        // 条件拼接和脱敏都在 service 里做，Controller 只负责收参和返回
        return ResultUtils.success(userService.find(userAccount));
    }
    @AuthCheck(mustRole = ADMIN_ROLE)
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteUserRequest deleteReq) {
        if (deleteReq == null || deleteReq.getId() == null || deleteReq.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户 id 不合法");
        }
        return ResultUtils.success(userService.removeById(deleteReq.getId()));
    }
    @PostMapping("/logout")//退出登录接口
    public BaseResponse<Integer> userLogout(HttpServletRequest request) {
        // 关键：让 session 失效，否则 JSESSIONID 还有效，刷新就又是登录态
        return ResultUtils.success(userService.userLogout(request));
    }
    @AuthCheck(mustRole = ADMIN_ROLE)
    @GetMapping("/list")
    public BaseResponse<IPage<UserDTO>> getUserPage(
            @RequestParam(defaultValue = "1")  long current,//current从当前第几页，
                                                            // @RequestParam注解用来告诉SpringMVC去URL地址后面找current的值，然后赋值给current变量
                                                            // defaultValue用来在前端没传current的时候做兜底，默认从第一页开始
            @RequestParam(defaultValue = "10") long pageSize,//pageSize一页多少条
            UserQuery query) //query为普通pojo类，SpringMVC会自动将URL上剩下的参数，按属性名匹配，反射调用setter赋值到query里面
    {
        return ResultUtils.success(userService.getUserPage(new Page<>(current, pageSize), query));
    }
    @AuthCheck
    @PostMapping("/update")
    public BaseResponse<User> updateUserInfo(@RequestBody UserUpdateRequest req, HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不全");
        }
        User loginUser = userService.getLoginUser(request);
        boolean success = userService.updateUserInfo(req, loginUser);
        if (!success) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "更新失败，请稍后重试");
        }
        // 回传更新后的脱敏用户，前端拿它直接刷新全局状态
        return ResultUtils.success(userService.getsafetyUser(userService.getById(loginUser.getId())));
    }

    /**
     * 上传头像（multipart/form-data，字段名 file）
     */
    @AuthCheck
    @PostMapping("/update/avatar")
    public BaseResponse<User> updateAvatar(
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.updateAvatar(file, loginUser));
    }

    @AuthCheck
    @PostMapping("/update/password")
    public BaseResponse<Boolean> updatePassword(@RequestBody UserUpdatePasswordRequest req,HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"参数不全");
        }
        User loginUser = userService.getLoginUser(request);
        boolean success = userService.updatePassword(req, loginUser);
        if (success) {
            // 改密后立即销毁当前会话，强制用新密码重新登录
            request.getSession().invalidate();
        }
        return ResultUtils.success(success);
    }
    
}
