package com.cycads.crypto.helper.api;

/**
 * 加密操作运行时异常 — 替代原生的 {@link RuntimeException} 包装。
 */
public class CryptoOperationException extends RuntimeException {

    public CryptoOperationException(String message) {
        super(message);
    }

    public CryptoOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
