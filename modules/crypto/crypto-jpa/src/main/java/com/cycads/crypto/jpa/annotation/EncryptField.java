package com.cycads.crypto.jpa.annotation;

import java.lang.annotation.*;

/**
 * 加密字段
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EncryptField {

    String strategy() default "";

}