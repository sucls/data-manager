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

    PENDING("待审核"),
    ENABLE("正常启用"),
    DISABLE("管理员禁用"),
    LOCKED("密码锁定"),
    EXPIRED("账号过期"),
    CANCEL("已注销");

    // 前端展示中文说明
    private final String text;

    UserStatus(String text) {
        this.text = text;
    }

    @JsonValue
    public String getName() {
        return name();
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
