package com.cycads.base.dataaccess.web;

import com.cycads.base.dataaccess.constant.DataAccessConstants;
import com.cycads.base.dataaccess.entity.DataAuthority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.Collections;
import java.util.List;

/**
 * 数据访问查找器
 */
public class DataAccessFinder implements InitializingBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataAccessFinder.class);

    private DataAccessClientDelegate dataAccessClient;

    private CacheManager cacheManager;

    @Autowired(required = false)
    public void setDataAccessClient(DataAccessClientDelegate dataAccessClient) {
        this.dataAccessClient = dataAccessClient;
    }

    @Autowired(required = false)
    public void setCacheManager(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /**
     *
     * @param authType
     * @param authId
     * @return
     */
    public List<DataAuthority> findAuthDataWithAuthId(String authType, String authId) {
        String dataKey = buildDataKey(authType, authId);

        List<DataAuthority> dataAuthorities = null;
        Cache cache = getCache();
        if (cache != null) {
            dataAuthorities = cache.get(dataKey, List.class);
        }
        if (dataAuthorities == null) {
            dataAuthorities = dataAccessClient.findDataAuthorities(authType, authId);
            if (dataAuthorities == null) {
                dataAuthorities = Collections.emptyList();
            }
        }
        return dataAuthorities;
    }

    private String buildDataKey(String authType, String authId) {
        return String.join("_", authType, authId);
    }

    private Cache getCache() {
        Cache cache = cacheManager.getCache(DataAccessConstants.CACHE_NAME);
        if (cache == null) {
            LOGGER.warn("数据权限缓存【{}】不存在", DataAccessConstants.CACHE_NAME);
        }
        return cache;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (cacheManager == null) {
            LOGGER.warn("数据权限缓存CacheManager不存在");
        } else {
            LOGGER.info("数据权限使用缓存CacheManager:{}", cacheManager.getClass());
        }
    }

}
