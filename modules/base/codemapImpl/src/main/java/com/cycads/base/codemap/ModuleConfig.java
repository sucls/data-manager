package com.cycads.base.codemap;

import com.cycads.common.base.repository.BaseRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration("base.codemap.config")
@EnableJpaRepositories(basePackages = "com.cycads.base.codemap.repository", repositoryBaseClass = BaseRepository.class)
@EntityScan(basePackages = "com.cycads.base.codemap.entity")
@ComponentScan
public class ModuleConfig {

}
