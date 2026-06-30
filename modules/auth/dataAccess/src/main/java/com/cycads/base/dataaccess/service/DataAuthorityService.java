package com.cycads.base.dataaccess.service;

import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.common.base.service.BaseService;

import java.util.List;

/**
 * 数据权限服务
 */
public interface DataAuthorityService extends BaseService<DataAuthority, Long> {

    List<DataAuthority> findDataAuthorities(String authType, String authId);

    List<DataAuthority> saveAuthorities(String authType, String authId, List<DataAuthority> accessObjects);

    void deleteDataAuthority(String authType, String authId);
}
