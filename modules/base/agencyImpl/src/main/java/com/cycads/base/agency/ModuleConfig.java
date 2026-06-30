package com.cycads.base.agency;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 模块配置
 */
@Configuration("base.agency.config")
@EnableJpaRepositories(basePackages = "com.cycads.base.agency.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.base.agency.entity")
@EnableCaching
public class ModuleConfig {

}
