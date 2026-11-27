package com.xingqiu.pojo.domain.Request;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserUpdatePasswordRequest implements Serializable {
    private String oldPassword;
    private String newPassword;
    private String checkPassword;
    private static final long serialVersionUID = 1L;
}
