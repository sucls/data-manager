package com.cycads.security.principal;

import java.util.Arrays;

/**
 * AccountStatus
 */

public enum PrincipalStatus {

    /**
     * 账号过期
     */
    accountExpired,
    /**
     * 账号被锁
     */
    accountLocked,
    /**
     * 凭证过期
     */
    credentialsExpired,
    /**
     * 账号被禁用
     */
    disabled;

    public static PrincipalStatus from(String status) {
        return Arrays.stream(values())
                .filter(s -> s.name().equals(status))
                .findFirst()
                .orElse(null);
    }

}
