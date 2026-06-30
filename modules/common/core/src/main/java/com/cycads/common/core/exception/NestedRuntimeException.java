package com.cycads.common.core.exception;

public abstract class NestedRuntimeException extends org.springframework.core.NestedRuntimeException {
    public NestedRuntimeException(String msg) {
        super(msg);
    }

    public NestedRuntimeException(String msg, Throwable cause) {
        super(msg, cause);
    }

}
