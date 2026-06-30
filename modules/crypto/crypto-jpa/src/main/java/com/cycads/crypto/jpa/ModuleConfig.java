package com.cycads.crypto.jpa;

import com.cycads.crypto.jpa.repository.JpaRepositoryAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration("crypto.jpa.config")
public class ModuleConfig {

    @Bean
    public JpaRepositoryAspect jpaRepositoryAspect() {
        return new JpaRepositoryAspect();
    }

}
