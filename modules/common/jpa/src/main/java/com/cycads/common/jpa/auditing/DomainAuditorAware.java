package com.cycads.common.jpa.auditing;

import com.cycads.common.core.jpa.AuditorResolver;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

/**
 * 领域 Auditor 感知
 * <p>
 * 通过注入的 {@link AuditorResolver} SPI 列表从认证信息中提取操作者标识。
 * 所有 resolver 依次尝试，第一个返回非空结果的作为当前 auditor；
 * 若无 resolver 匹配，则回落为 {@link Authentication#getName()}。
 * </p>
 */
public class DomainAuditorAware implements AuditorAware<String> {

    private final List<AuditorResolver> resolvers;

    public DomainAuditorAware(List<AuditorResolver> resolvers) {
        this.resolvers = resolvers;
    }

    @Override
    public Optional<String> getCurrentAuditor() {
        for (AuditorResolver resolver : resolvers) {
            Optional<String> result = resolver.resolveAuditor();
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.ofNullable(null);
    }

}
