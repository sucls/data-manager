package com.cycads.common.jpa;

import com.cycads.common.jpa.auditing.DomainAuditorAware;
import com.cycads.common.jpa.comment.CommentHibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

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
     *
     * @return
     */
    @Bean
    public DomainAuditorAware domainAuditorAware() {
        return new DomainAuditorAware();
    }

}
