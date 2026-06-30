package com.cycads.base.dataaccess.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataAccessParam {

    /**
     *
     * @return
     */
    String authType() default "";

    /**
     *
     * @return
     */
    String dataType() default "";

}
