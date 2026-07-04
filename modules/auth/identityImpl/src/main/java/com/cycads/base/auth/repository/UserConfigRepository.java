package com.cycads.base.auth.repository;

import com.cycads.base.auth.entity.UserConfig;
import com.cycads.common.base.repository.IRepository;

import java.util.List;

/** 用户配置数据访问 */
public interface UserConfigRepository extends IRepository<UserConfig, Long> {

    List<UserConfig> findByUserId(Long userId);
}
