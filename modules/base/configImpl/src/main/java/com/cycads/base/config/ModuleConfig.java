package com.cycads.base.config;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration("base.config.config")
@EnableJpaRepositories(basePackages = "com.cycads.base.config.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.base.config.entity")
@ComponentScan
public class ModuleConfig {
}
