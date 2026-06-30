package com.cycads.base.dataaccess.service.impl;

import com.cycads.base.dataaccess.entity.DataAuthorityGroup;
import com.cycads.base.dataaccess.repository.DataAuthorityGroupRepository;
import com.cycads.base.dataaccess.service.DataAuthorityGroupService;
import com.cycads.common.base.service.BaseServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 数据权限组服务实现
 */
@Service
public class DataAuthorityGroupServiceImpl extends BaseServiceImpl<DataAuthorityGroup, Long> implements DataAuthorityGroupService {

    private final DataAuthorityGroupRepository dataAuthorityGroupRepository;

    public DataAuthorityGroupServiceImpl(DataAuthorityGroupRepository repository) {
        super(repository);
        this.dataAuthorityGroupRepository = repository;
    }

}
