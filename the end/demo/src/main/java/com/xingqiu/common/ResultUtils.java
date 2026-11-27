package com.xingqiu.common;

/**
 *封装两种返回结果，成功和失败
 */
public class ResultUtils {
    public static<T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0,data,"ok");
    }

    /**
     * 失败响应：code 用 ErrorCode 里的值，data 为空
     */
    public static<T> BaseResponse<T> error(int code, String msg) {
        return new BaseResponse<>(code, null, msg);
    }
}
