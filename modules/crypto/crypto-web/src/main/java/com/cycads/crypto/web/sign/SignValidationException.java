package com.cycads.crypto.web.sign;

import org.springframework.security.core.AuthenticationException;

/**
 * 签名Validation异常
 */
public class SignValidationException extends AuthenticationException {

    public SignValidationException(String msg) {
        super(msg);
    }

    public SignValidationException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
