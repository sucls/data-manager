package com.cycads.base.dataaccess.service.impl;

import com.cycads.base.dataaccess.constant.DataAccessConstants;
import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.base.dataaccess.repository.DataAuthorityRepository;
import com.cycads.base.dataaccess.service.DataAuthorityClientService;
import com.cycads.base.dataaccess.service.DataAuthorityService;
import com.cycads.common.base.service.BaseServiceImpl;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数据权限服务实现
 */
@Service
public class DataAuthorityServiceImpl extends BaseServiceImpl<DataAuthority, Long> implements DataAuthorityService, DataAuthorityClientService {

    private final DataAuthorityRepository dataAuthorityRepository;
    private final CacheManager cacheManager;

    public DataAuthorityServiceImpl(DataAuthorityRepository repository, CacheManager cacheManager) {
        super(repository);
        this.dataAuthorityRepository = repository;
        this.cacheManager = cacheManager;
    }

    @Override
    public List<DataAuthority> findDataAuthorities(String authType) {
        return dataAuthorityRepository.findByAuthType(authType);
    }

    @Cacheable(cacheNames = DataAccessConstants.CACHE_NAME, key = "#p0+'_'+#p1")
    @Override
    public List<DataAuthority> findDataAuthorities(String authType, String authId) {
        return dataAuthorityRepository.findByAuthTypeAndAuthId(authType, authId);
    }

    @Override
    public List<DataAuthority> findDataAuthorities(String authType, String authId, String dataType) {
        return dataAuthorityRepository.findByAuthTypeAndAuthIdAndDataType(authType, authId, dataType);
    }

    @Override
    public List<DataAuthority> findDataAuthorities(String authType, String authId, String dataType, String dataId) {
        return dataAuthorityRepository.findByAuthTypeAndAuthIdAndDataTypeAndDataId(authType, authId, dataType, dataId);
    }

    @Transactional
    @CachePut(cacheNames = DataAccessConstants.CACHE_NAME, key = "#p0+'_'+#p1")
    @Override
    public List<DataAuthority> saveAuthorities(String authType, String authId, List<DataAuthority> accessObjects) {
        deleteDataAuthority(authType, authId);
        return dataAuthorityRepository.saveAll(accessObjects);
    }

    @Transactional
    @CacheEvict(cacheNames = DataAccessConstants.CACHE_NAME, key = "#p0+'_'+#p1")
    @Override
    public void deleteDataAuthority(String authType, String authId) {
        dataAuthorityRepository.deleteByAuthTypeAndAuthId(authType, authId);
    }
}
