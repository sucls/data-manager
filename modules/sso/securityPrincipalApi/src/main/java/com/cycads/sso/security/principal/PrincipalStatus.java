package com.cycads.sso.security.principal;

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

    public interface StatusConverter {
        PrincipalStatus status();
    }

}
