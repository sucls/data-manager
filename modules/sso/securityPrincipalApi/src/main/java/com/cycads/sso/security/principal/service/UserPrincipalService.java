package com.cycads.sso.security.principal.service;


import com.cycads.sso.security.principal.UserPrincipal;
import org.springframework.core.Ordered;

/**
 * IAccount服务
 */
public interface UserPrincipalService extends Ordered {

    UserPrincipal findByUsername(String username);

    @Override
    default int getOrder() {
        return 0;
    }
}
