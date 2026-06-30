package com.cycads.base.config.service.impl;

import com.cycads.base.config.entity.Config;
import com.cycads.base.config.repository.ConfigRepository;
import com.cycads.base.config.service.ConfigService;
import com.cycads.common.base.orm.Condition;
import com.cycads.common.base.orm.Pager;
import com.cycads.common.base.orm.PagerRecords;
import com.cycads.common.base.service.BaseServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 配置服务实现
 */
@Service
public class ConfigServiceImpl extends BaseServiceImpl<Config, Long> implements ConfigService {

    private ConfigRepository configRepository;

    public ConfigServiceImpl(ConfigRepository configRepository) {
        super(configRepository);
        this.configRepository = configRepository;
    }

    @Override
    public PagerRecords findByPager(Pager pager, Config config) {
        List<Condition> conditions = new ArrayList<>();
        if (StringUtils.isNotBlank(config.getName())) {
            conditions.add(new Condition("name", Condition.Operator.LIKE.name(), config.getName()));
        }
        if (StringUtils.isNotBlank(config.getValue())) {
            conditions.add(new Condition("value", Condition.Operator.LIKE.name(), config.getValue()));
        }
        return configRepository.findByPager(pager, conditions, null);
    }

    @Override
    public Optional<Config> findByName(String name, String scope) {
        if (StringUtils.isEmpty(scope)) {
            return configRepository.findOneByName(name);
        }
        return configRepository.findOneByNameAndScope(name, scope);
    }

    @Override
    public Optional<Config> updateConfig(String name, String value, String scope) {
        Optional<Config> configOptional = findByName(name, scope);
        Config config;
        if (configOptional.isPresent()) {
            config = configOptional.get();
            config.setValue(value);
        } else {
            config = new Config(name, value, scope);
        }
        return Optional.of(configRepository.save(config));
    }
}
