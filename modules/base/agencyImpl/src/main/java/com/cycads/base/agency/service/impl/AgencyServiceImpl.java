package com.cycads.base.agency.service.impl;


import com.cycads.base.agency.entity.Agency;
import com.cycads.base.agency.repository.AgencyRepository;
import com.cycads.base.agency.service.AgencyService;
import com.cycads.common.base.repository.IRepository;
import com.cycads.common.base.service.BaseServiceImpl;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import static com.cycads.base.agency.constant.AgencyConstants.CACHE_AGENCY;

/**
 * 机构服务实现
 */
@Service
public class AgencyServiceImpl extends BaseServiceImpl<Agency, Long> implements AgencyService {

    public AgencyServiceImpl(AgencyRepository repository) {
        super(repository);
    }

    @Cacheable(cacheNames = CACHE_AGENCY, key = "#p0")
    @Override
    public Agency findById(Long id) {
        return super.findById(id);
    }

    @CachePut(cacheNames = CACHE_AGENCY, key = "#result.id")
    @Override
    public Agency save(Agency entity) {
        return super.save(entity);
    }

    @CacheEvict(cacheNames = CACHE_AGENCY, key = "#p0")
    @Override
    public int deleteById(Long id) {
        return super.deleteById(id);
    }
}
