package com.cycads.sso.security.principal.adapter.service;


import com.cycads.sso.security.principal.adapter.exception.UserServiceNotFoundException;
import com.cycads.sso.security.principal.UserPrincipal;
import com.cycads.sso.security.principal.service.UserPrincipalService;
import com.cycads.sso.security.principal.service.UserPrincipalUserDetailsMapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.OrderComparator;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 登录用户详情服务
 */
public class CompositeUserPrincipalUserDetailsService implements UserDetailsService, ApplicationContextAware {

    private List<UserPrincipalService> accountServices;

    private UserPrincipalUserDetailsMapper userPrincipalUserDetailsMapper;

    public void setUserDetailsParser(UserPrincipalUserDetailsMapper userPrincipalUserDetailsMapper) {
        this.userPrincipalUserDetailsMapper = userPrincipalUserDetailsMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (accountServices == null) {
            throw new UserServiceNotFoundException("用户服务不存在");
        }

        UserPrincipal account = null;
        for (UserPrincipalService accountService : accountServices) {
            account = accountService.findByUsername(username);
            if (account != null) {
                break;
            }
        }

        if (account == null) {
            throw new UsernameNotFoundException(String.format("根据用户名【%s】获取用户失败", username));
        }
        return convertUserDetails(account);
    }

    private UserDetails convertUserDetails(UserPrincipal account) {
        if (userPrincipalUserDetailsMapper != null) {
            return userPrincipalUserDetailsMapper.parse(account);
        }

        return User.withUsername(account.getUsername())
                .password(account.getPassword())
                .authorities(AuthorityUtils.createAuthorityList(account.getRoles()))
                .accountExpired(account.isExpired())
                .accountLocked(account.isLocked())
                .credentialsExpired(account.isCredentialsExpired())
                .disabled(account.isDisabled())
                .build();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, UserPrincipalService> accountServiceMap
                = BeanFactoryUtils.beansOfTypeIncludingAncestors(applicationContext, UserPrincipalService.class, true, false);
        if (!accountServiceMap.isEmpty()) {
            this.accountServices = new ArrayList<>(accountServiceMap.values());
            Collections.sort(this.accountServices, OrderComparator.INSTANCE);
        }
    }
}
