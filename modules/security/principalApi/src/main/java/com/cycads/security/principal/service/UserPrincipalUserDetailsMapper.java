package com.cycads.security.principal.service;


import com.cycads.security.principal.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 用户详情Parser
 */
public interface UserPrincipalUserDetailsMapper {

    UserDetails parse(UserPrincipal account);

}
