package com.cycads.base.auth;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** 身份认证模块配置 */
@Configuration("base.operator.config")
@EnableJpaRepositories(basePackages = "com.cycads.base.auth.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.base.auth.entity")
@EnableCaching
public class ModuleConfig {
}
