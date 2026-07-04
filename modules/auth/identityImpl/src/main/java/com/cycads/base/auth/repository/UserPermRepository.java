package com.cycads.base.auth.repository;

import com.cycads.base.auth.entity.UserPerm;
import com.cycads.common.base.repository.IRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** 用户权限数据访问 */
public interface UserPermRepository extends IRepository<UserPerm, Long> {

    @Query("SELECT p.expression FROM Perm p LEFT JOIN UserPerm up on up.permId = p.id WHERE up.userId = :userId")
    List<String> getUserPermExpressions(@Param("userId") Long userId);

}
