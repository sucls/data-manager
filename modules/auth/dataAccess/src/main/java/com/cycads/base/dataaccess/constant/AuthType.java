package com.cycads.base.dataaccess.constant;

import java.util.Arrays;

/**
 * 认证Type
 */
public enum AuthType {

    /**
     * 数据
     */
    data,

    /**
     * 权限组
     */
    group;

    public static AuthType from(String authType) {
        return Arrays.stream(values()).filter(it -> it.name().equals(authType)).findFirst().orElse(null);
    }
}
