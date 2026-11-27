package com.xingqiu.pojo.domain.Request;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户注册请求体
 */
@Data
public class UserRegisterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 8908349154896011216L;
    String userAccount;
    String userPassword;
    String checkPassword;
    String planetCode;
}
