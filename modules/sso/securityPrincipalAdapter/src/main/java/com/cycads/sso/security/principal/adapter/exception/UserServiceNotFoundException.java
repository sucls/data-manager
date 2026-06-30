package com.cycads.sso.security.principal.adapter.exception;


import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * 用户服务NotFound异常
 */
public class UserServiceNotFoundException extends UsernameNotFoundException {
    public UserServiceNotFoundException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public UserServiceNotFoundException(String msg) {
        super(msg);
    }
}
