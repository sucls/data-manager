package com.cycads.base.dataaccess;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration("base.dataaccess.config")
@EnableJpaRepositories(basePackages = "com.cycads.base.dataaccess.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.base.dataaccess.entity")
@EnableCaching
public class ModuleConfig {

}
