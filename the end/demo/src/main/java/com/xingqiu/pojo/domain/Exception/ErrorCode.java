package com.xingqiu.pojo.domain.Exception;

public interface ErrorCode {
    int PARAMS_ERROR = 40000;
    int NOT_LOGIN_ERROR = 40100; // 未登录
    int FORBIDDEN_ERROR = 40300; // 无权限/账号封禁
    int NOT_FOUND_ERROR = 40400; // 接口不存在
    int SYSTEM_ERROR = 50000; // 服务器内部错误
}
