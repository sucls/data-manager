package com.cycads.security.common;


import org.springframework.security.config.annotation.web.builders.HttpSecurity;

/**
 * HttpSecurityConfigure
 */
@FunctionalInterface
public interface HttpSecurityConfigure {

    void configure(HttpSecurity http);

}
