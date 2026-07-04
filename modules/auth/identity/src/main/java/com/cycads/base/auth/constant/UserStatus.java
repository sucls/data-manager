package com.cycads.base.auth.constant;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * @author sucl
 * @date 2026/6/30 10:23
 * @since 1.0.0
 */
public enum UserStatus {

    EXPIRED("accountExpired","账号过期"),
    CREDENTIALS_EXPIRED("credentialsExpired","凭证过期"),
    LOCKED("accountLocked","账号被锁"),
    DISABLE("disabled","账号被禁用");

    private final String code;
    private final String text;

    UserStatus(String code, String text) {
        this.code = code;
        this.text = text;
    }

    @JsonValue
    public String getName() {
        return name();
    }

    public String getCode() {
        return code;
    }

    @JsonCreator
    public static UserStatus parse(String input) {
        if (input == null) {
            return null;
        }
        // 统一转大写，忽略前端传入大小写
        String upper = input.trim().toUpperCase();
        return Arrays.stream(values()).filter(status -> status.name().equals(upper)).findFirst()
                .orElseThrow(()->
                    new IllegalArgumentException("无效用户状态值：" + input)
                );
    }
}
