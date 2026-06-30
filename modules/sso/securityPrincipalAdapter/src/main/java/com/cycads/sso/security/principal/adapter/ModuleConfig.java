package com.cycads.sso.security.principal.adapter;


import com.cycads.sso.security.principal.service.UserPrincipalUserDetailsMapper;
import com.cycads.sso.security.principal.adapter.service.CompositeUserPrincipalUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 模块配置
 */
@Configuration("config.sso.account")
public class ModuleConfig {

    @Bean
    public CompositeUserPrincipalUserDetailsService loginUserDetailsService(@Autowired(required = false) UserPrincipalUserDetailsMapper userPrincipalUserDetailsMapper) {
        CompositeUserPrincipalUserDetailsService compositeUserPrincipalUserDetailsService = new CompositeUserPrincipalUserDetailsService();
        compositeUserPrincipalUserDetailsService.setUserDetailsParser(userPrincipalUserDetailsMapper);
        return compositeUserPrincipalUserDetailsService;
    }
}
