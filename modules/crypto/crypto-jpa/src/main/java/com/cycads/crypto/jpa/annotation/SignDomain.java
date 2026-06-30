package com.cycads.crypto.jpa.annotation;


import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * 签名领域
 */
@MappedSuperclass
public interface SignDomain {

    /**
     * 设置签名值
     *
     * @param value
     */
    void setHmac(String value);

}
