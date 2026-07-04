package com.cycads.security.principal;


import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * IAccount
 */
public interface UserPrincipal extends UserDetails{

    String getId();

    String getUsername();

    String getPassword();

    String getCaption();

    PrincipalStatus getStatus();

    List<String> getRoles();

    List<String> getPermissions();

    default Map<String, Object> getConfigs(){
        return Map.of();
    }

    @Override
    default Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        if(  getRoles() != null ){
            authorities.addAll(AuthorityUtils.createAuthorityList(getRoles()));
        }
        if( getPermissions() != null ){
            authorities.addAll(AuthorityUtils.createAuthorityList(getPermissions()));
        }
        return authorities;
    }

    @Override
    default boolean isAccountNonExpired() {
        return !( getStatus() != null && getStatus() == PrincipalStatus.accountExpired );
    }

    @Override
    default boolean isAccountNonLocked() {
        return !( getStatus() != null && getStatus() == PrincipalStatus.accountLocked );
    }

    @Override
    default boolean isCredentialsNonExpired() {
        return !(getStatus() != null && getStatus() == PrincipalStatus.credentialsExpired);
    }

    @Override
    default boolean isEnabled() {
        return !(getStatus() != null && getStatus() == PrincipalStatus.disabled);
    }
    
}
