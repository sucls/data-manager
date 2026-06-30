package com.cycads.base.auth.repository;

import com.cycads.base.auth.entity.Menu;
import com.cycads.base.auth.entity.RoleMenu;
import com.cycads.common.base.repository.IRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** 角色菜单数据访问 */

/** 角色菜单数据访问 */
public interface RoleMenuRepository extends IRepository<RoleMenu, Long> {

    @Query("from Menu m LEFT JOIN RoleMenu rm on rm.menuId = m.id where rm.roleName = :roleName")
    List<Menu> gerRoleMenus(@Param("roleName") Long roleName);

}
