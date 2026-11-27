package com.xingqiu.common;

import java.io.Serializable;

/**
 * 统一相应封装类，统一后端返回给前端的JSON格式
 * code 自定义业务码
 * msg 提示信息
 * data 真正要返回的数据，由<T>泛型决定
 * @param <T>
 */
public class BaseResponse<T> implements Serializable {//implement Serializable支持序列化，方便 Redis 缓存、网络传输
    public int code;
    public String msg;
    public T data;

    public BaseResponse() {}
    public BaseResponse(int code, T data, String msg) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public BaseResponse(int code, T data) {
        this(code, data, "");
    }

}
