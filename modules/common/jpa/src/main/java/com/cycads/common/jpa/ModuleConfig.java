package com.cycads.common.jpa;

import com.cycads.common.core.jpa.AuditorResolver;
import com.cycads.common.jpa.auditing.DomainAuditorAware;
import com.cycads.common.jpa.auditing.UserPrincipalAuditorResolver;
import com.cycads.common.jpa.comment.CommentHibernatePropertiesCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.List;

@Configuration("common.jpa")
@EnableJpaAuditing
public class ModuleConfig {

    /**
     * JPA 列注释
     *
     * @return
     */
    @Bean
    public CommentHibernatePropertiesCustomizer hibernateProperties() {
        return new CommentHibernatePropertiesCustomizer();
    }

    /**
     * JPA Domain 审计
     * <p>
     * 注入所有 {@link AuditorResolver} bean，用于从认证信息中提取操作者标识。
     * </p>
     *
     * @param resolvers 可用的 AuditorResolver SPI 实现列表
     * @return DomainAuditorAware
     */
    @Bean
    public DomainAuditorAware domainAuditorAware(List<AuditorResolver> resolvers) {
        return new DomainAuditorAware(resolvers);
    }

    /**
     * SSO UserPrincipal Auditor 解析器
     * <p>
     * 从 SSO 的 {@code UserPrincipal} 中提取用户 ID 作为 auditor。
     * 仅当 classpath 中存在 {@code sso-security-principal-api} 时生效。
     * </p>
     */
    @Bean
    @ConditionalOnClass(name = "com.cycads.sso.security.principal.UserPrincipal")
    public AuditorResolver userPrincipalAuditorResolver() {
        return new UserPrincipalAuditorResolver();
    }

}
