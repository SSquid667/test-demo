package com.xingqiu.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 密码加密工具
 *
 * 新密码一律 BCrypt（自带随机盐，同一个密码每次加密结果都不同，彩虹表无效）。
 * 老数据还是 MD5(盐+密码)，登录校验时兼容，登录成功后自动升级成 BCrypt，
 * 不用停机做数据迁移。
 */
public final class PasswordUtils {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /** 老版本 MD5 用的盐，只用于兼容历史数据 */
    private static final String LEGACY_SALT = "yupi";

    private PasswordUtils() {
    }

    /**
     * 加密明文密码
     */
    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /**
     * 校验密码：自动兼容 BCrypt 和老的 MD5 密文
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        //matches(用户明文输入，数据库密文)，为了判断是哪一种加密
        if (StringUtils.isAnyBlank(rawPassword, storedPassword)) {
            return false;
        }
        if (isBcrypt(storedPassword)) {//是Bcrypt
            return ENCODER.matches(rawPassword, storedPassword);//返回校验结果boolean
        }
        //否则自己拼接盐+密码算MD5,再比对
        String legacy = DigestUtils.md5DigestAsHex((LEGACY_SALT + rawPassword).getBytes(StandardCharsets.UTF_8));
        return legacy.equals(storedPassword);
    }

    /**
     * 是否是 BCrypt 密文（$2a$ / $2b$ / $2y$ 开头）
     */
    public static boolean isBcrypt(String storedPassword) {
        return storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$");
    }
}
