package com.cycads.base.dataaccess.repository;

import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.common.base.repository.IRepository;

import java.util.List;

/**
 * 数据权限数据访问
 */
public interface DataAuthorityRepository extends IRepository<DataAuthority, Long> {

    List<DataAuthority> findByAuthType(String authType);

    List<DataAuthority> findByAuthTypeAndAuthId(String authType, String authId);

    List<DataAuthority> findByAuthTypeAndAuthIdAndDataType(String authType, String authId, String dataType);

    List<DataAuthority> findByAuthTypeAndAuthIdAndDataTypeAndDataId(String authType, String authId, String dataType, String dataId);

    void deleteByAuthTypeAndAuthId(String authType, String authId);
}
