package com.cycads.crypto.jpa.annotation;

import java.lang.annotation.*;

/**
 * 加密标识
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface EncryptRepository {

}