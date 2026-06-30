package com.cycads.base.config.service;

import com.cycads.base.config.entity.Config;
import com.cycads.common.base.orm.Pager;
import com.cycads.common.base.orm.PagerRecords;
import com.cycads.common.base.service.BaseService;

import java.util.Optional;

/**
 * 配置服务
 */
public interface ConfigService extends BaseService<Config, Long> {
    PagerRecords findByPager(Pager pager, Config config);

    Optional<Config> findByName(String name, String scope);

    default Optional<Config> updateConfig(String name, String value, String scope) {
        return Optional.empty();
    }
}
