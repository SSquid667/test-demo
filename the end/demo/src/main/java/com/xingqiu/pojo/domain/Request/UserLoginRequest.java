package com.xingqiu.pojo.domain.Request;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
@Data
public class UserLoginRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 5757114569669227587L;

    String userAccount;
    String userPassword;
}
