package com.cycads.common.jpa.auditing;

import com.cycads.common.core.jpa.AuditorResolver;
import com.cycads.sso.security.principal.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 基于 {@link UserPrincipal} 的 Auditor 解析器
 * <p>
 * 适用于 SSO 认证体系，从 {@link UserPrincipal} 中提取用户 ID 作为 JPA auditor。
 * 仅在 classpath 中存在 {@code sso-security-principal-api} 时生效。
 * </p>
 *
 * @see DomainAuditorAware
 */
public class UserPrincipalAuditorResolver implements AuditorResolver {

    @Override
    public Optional<String> resolveAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if ( authentication != null && authentication.getPrincipal() instanceof UserPrincipal account) {
            return Optional.of(account.getId());
        }
        return Optional.empty();
    }
}
