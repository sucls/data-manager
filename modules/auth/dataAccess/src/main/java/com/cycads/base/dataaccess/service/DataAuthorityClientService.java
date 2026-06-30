package com.cycads.base.dataaccess.service;

import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.common.base.service.BaseService;

import java.util.List;

/**
 * 数据权限服务
 */
public interface DataAuthorityClientService {

    List<DataAuthority> findDataAuthorities(String authType);

    List<DataAuthority> findDataAuthorities(String authType, String authId);

    List<DataAuthority> findDataAuthorities(String authType, String authId, String dataType);

    List<DataAuthority> findDataAuthorities(String authType, String authId, String dataType, String dataId);
}
