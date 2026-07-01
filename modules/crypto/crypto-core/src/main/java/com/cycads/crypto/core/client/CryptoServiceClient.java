package com.cycads.crypto.core.client;


import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import com.cycads.crypto.core.config.CryptoProperties;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 加密服务客户端
 */
public class CryptoServiceClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(CryptoServiceClient.class);

    private RestTemplate restTemplate;

    /**
     * token缓存时间, 和过期时间相近
     */
    private int tokenCacheTimeout = 500;

    public void setTokenCacheTimeout(int tokenCacheTimeout) {
        this.tokenCacheTimeout = tokenCacheTimeout;
    }

    /**
     * token缓存
     */
    private Cache<String, String> tokenCache = CacheBuilder.newBuilder()
            .expireAfterWrite(tokenCacheTimeout, TimeUnit.SECONDS) //写入多久没更新自动过期
//            .refreshAfterWrite(3600, TimeUnit.SECONDS)//上一次更新后多久自动刷新
            .maximumSize(100)
            .removalListener((RemovalListener) notification -> LOGGER.warn("缓存【{}】的值【{}】失效", notification.getKey(), notification.getValue())).build();

    private CryptoProperties properties;

    public CryptoServiceClient(CryptoProperties properties) {
        this.properties = properties;
        this.restTemplate = new RestTemplate();
    }

    public String getEncodingId() {
        return "custom";
    }

    /**
     * 加密
     *
     * @param rawData base64后的原始数据
     * @return
     */
    public DataResult.Result encrypt(String rawData) {
        // todo
        return null;
    }

    /**
     * 解密
     *
     * @param encData base64后的加密数据
     * @return
     */
    public DataResult.Result decrypt(String encData) {
        // todo
        return null;
    }


    /**
     * 登录验签
     *
     * @param inData
     * @param signedData
     * @return
     */
    public DataResult.SignResult loginVerifySign(String cert, String inData, String signedData) {
        // todo
        return null;
    }

    /**
     * 根据业务数据生成加密后的HMAC字段
     *
     * @param inData 需要计算HMAC数据的base64编码字符串
     * @return
     */
    public DataResult.Result genHmacValue(String inData) {
        // todo
        return null;
    }

    /**
     * Hmac校验
     *
     * @param inData
     * @param hmacData
     * @return
     */
    public boolean checkHmacValue(String inData, String hmacData) {
        DataResult.Result dataResult = genHmacValue(inData);
        if (dataResult != null && dataResult.isSuccess()) {
            return Strings.CS.equals(dataResult.getResult().getOutData(), hmacData);
        }
        return false;
    }
}
