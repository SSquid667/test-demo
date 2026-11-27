package com.xingqiu.interceptor;

import com.xingqiu.annotation.AuthCheck;
import com.xingqiu.pojo.domain.Exception.BusinessException;
import com.xingqiu.pojo.domain.Exception.ErrorCode;
import com.xingqiu.pojo.domain.User;
import com.xingqiu.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import static com.xingqiu.constant.UserConstant.ADMIN_ROLE;
import static com.xingqiu.constant.UserConstant.DEFALUT_ROLE;

/**
 * 鉴权拦截器
 *
 * 在进入 Controller 之前统一判断权限，避免每个方法里手写 isAdmin。
 * 只拦截带 @AuthCheck 的方法，其余接口（登录、注册）直接放行。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 静态资源等不是 Controller 方法，放行
        if (!(handler instanceof HandlerMethod handlerMethod)) {//如果handler为Controller方法，就将改方法(handler)赋值给handlerMethod，if外也能用
            return true;//只要进入到这里，说明方法不是Controller层的，直接放行，不会有handlerMethod变量
        }
        // 方法上的注解优先，没有再看类上有没有
        AuthCheck authCheck = handlerMethod.getMethodAnnotation(AuthCheck.class);
        if (authCheck == null) {
            authCheck = handlerMethod.getBeanType().getAnnotation(AuthCheck.class);
        }
        if (authCheck == null) {//方法和类上都没有，说明没有注解，放行
            return true; // 未标注 = 公开接口
        }
        // 未登录 / 用户被删 / 被封禁，会在这里抛异常，交给全局异常处理器
        User loginUser = userService.getLoginUser(request);

        if (authCheck.mustRole() == ADMIN_ROLE//接口要求的权限为1
                && (loginUser.getUserRole() == null || loginUser.getUserRole() == DEFALUT_ROLE) //当前用户的权限为空或等于默认权限
        ) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "无权限，仅管理员可操作");
        }
        return true;
    }
}
