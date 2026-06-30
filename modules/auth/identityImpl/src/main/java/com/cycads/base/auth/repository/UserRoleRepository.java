package com.cycads.base.auth.repository;

import com.cycads.base.auth.entity.UserRole;
import com.cycads.common.base.repository.IRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** 用户角色数据访问 */
public interface UserRoleRepository extends IRepository<UserRole, Long> {

    @Query("SELECT r.roleName FROM Role r LEFT JOIN UserRole ur on ur.roleId = r.id WHERE ur.userId = :userId")
    List<String> getUserRoleNames(@Param("userId") Long userId);

}
