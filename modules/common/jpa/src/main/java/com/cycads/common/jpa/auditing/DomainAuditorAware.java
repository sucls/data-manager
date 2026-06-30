package com.cycads.common.jpa.auditing;

import com.cycads.sso.security.principal.UserPrincipal;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 领域Auditor感知
 */
public class DomainAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if( authentication != null && authentication.isAuthenticated() ){
            if( authentication.getPrincipal() instanceof UserPrincipal account ){
                return Optional.of(account.getId());
            }
        }
        return Optional.ofNullable(null);
    }

}
