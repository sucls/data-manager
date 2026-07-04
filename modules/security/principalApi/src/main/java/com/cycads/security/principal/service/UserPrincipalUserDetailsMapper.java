package com.cycads.security.principal.service;


import com.cycads.security.principal.UserPrincipal;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 用户详情Parser
 */
public interface UserPrincipalUserDetailsMapper {

    UserDetails parse(UserPrincipal account);

    default UserDetails toUser(UserPrincipal account){
        return User.withUsername(account.getUsername())
                .password(account.getPassword())
                .authorities(AuthorityUtils.createAuthorityList(account.getRoles()))
                .accountExpired(!account.isAccountNonExpired())
                .accountLocked(!account.isAccountNonLocked())
                .credentialsExpired(!account.isCredentialsNonExpired())
                .disabled(!account.isEnabled())
                .build();
    }
}
