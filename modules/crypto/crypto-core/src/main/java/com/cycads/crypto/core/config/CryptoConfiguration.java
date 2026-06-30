package com.cycads.crypto.core.config;


import com.cycads.crypto.core.client.CryptoServiceClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 加密配置
 */
@Configuration
@EnableConfigurationProperties({CryptoProperties.class})
public class CryptoConfiguration {

    private final CryptoProperties properties;

    public CryptoConfiguration(CryptoProperties properties) {
        this.properties = properties;
    }

    @Bean
    public CryptoServiceClient serviceClient() {
        CryptoServiceClient client = new CryptoServiceClient(properties);
        if (properties.getTokenTimeout() != null) {
            client.setTokenCacheTimeout(properties.getTokenTimeout());
        }
        return client;
    }

}
