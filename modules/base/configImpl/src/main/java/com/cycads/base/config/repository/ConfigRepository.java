package com.cycads.base.config.repository;


import com.cycads.base.config.entity.Config;
import com.cycads.common.base.repository.IRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 配置数据访问
 */
public interface ConfigRepository extends IRepository<Config, Long> {

    Optional<Config> findOneByName(String name);

    Optional<Config> findOneByNameAndScope(String name, String scope);
}
