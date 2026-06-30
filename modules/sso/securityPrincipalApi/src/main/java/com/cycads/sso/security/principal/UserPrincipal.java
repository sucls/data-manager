package com.cycads.sso.security.principal;


import java.util.List;
import java.util.Map;

/**
 * IAccount
 */
public interface UserPrincipal extends PrincipalStatus.StatusConverter {

    String getId();

    String getUsername();

    String getPassword();

    String getCaption();

    List<String> getRoles();

    List<String> getPermissions();

    default Map<String, String> getUserConfig(){
        return Map.of();
    }

    @Override
    default PrincipalStatus status() {
        return null;
    }

    default boolean isExpired() {
        return status() != null && status() == PrincipalStatus.accountExpired;
    }

    default boolean isLocked() {
        return status() != null && status() == PrincipalStatus.accountLocked;
    }

    default boolean isCredentialsExpired() {
        return status() != null && status() == PrincipalStatus.credentialsExpired;
    }

    default boolean isDisabled() {
        return status() != null && status() == PrincipalStatus.disabled;
    }
}
