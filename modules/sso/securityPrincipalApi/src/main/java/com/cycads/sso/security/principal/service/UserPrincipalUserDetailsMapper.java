package com.cycads.sso.security.principal.service;


import com.cycads.sso.security.principal.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 用户详情Parser
 */
public interface UserPrincipalUserDetailsMapper {

    UserDetails parse(UserPrincipal account);

}
