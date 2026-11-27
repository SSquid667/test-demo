package com.xingqiu.pojo.domain.Exception;

import lombok.Getter;

@Getter // ← 加上 getCode()，全局异常处理器要读这个 code 才能翻译成 HTTP 状态码
public class BusinessException extends RuntimeException{
    private final int code;
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
