package com.cycads.base.auth.repository;

import com.cycads.base.auth.entity.User;
import com.cycads.common.base.repository.IRepository;

/** 用户数据访问 */
public interface UserRepository extends IRepository<User, Long> {

    User findByUsername(String username);
}
