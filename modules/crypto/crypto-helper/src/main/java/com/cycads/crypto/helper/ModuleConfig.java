package com.cycads.crypto.helper;

import com.cycads.crypto.helper.api.CryptoKeyManager;
import com.cycads.crypto.helper.api.CryptoService;
import com.cycads.crypto.helper.config.CryptoProperties;
import com.cycads.crypto.helper.impl.AutoGenKeyManager;
import com.cycads.crypto.helper.impl.BouncyCastleRsaCryptoService;
import com.cycads.crypto.helper.impl.ConfigFileKeyManager;
import com.cycads.crypto.helper.impl.FileKeyManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 加密模块 Spring 自动配置。
 * <p>
 * 根据 {@code crypto.key-source} 自动选择密钥管理器：
 * <ul>
 *   <li>{@code config}（默认）— {@link ConfigFileKeyManager}</li>
 *   <li>{@code auto} — {@link AutoGenKeyManager}</li>
 *   <li>{@code file} — {@link FileKeyManager}</li>
 * </ul>
 * 可通过自定义 {@link CryptoKeyManager} Bean 覆盖。
 * </p>
 */
@Configuration
@EnableConfigurationProperties(CryptoProperties.class)
public class ModuleConfig {

    @Bean
    @ConditionalOnProperty(name = "crypto.key-source", havingValue = "config", matchIfMissing = true)
    @ConditionalOnMissingBean(CryptoKeyManager.class)
    public CryptoKeyManager configFileKeyManager(CryptoProperties properties) {
        return new ConfigFileKeyManager(properties);
    }

    @Bean
    @ConditionalOnProperty(name = "crypto.key-source", havingValue = "auto")
    @ConditionalOnMissingBean(CryptoKeyManager.class)
    public CryptoKeyManager autoGenKeyManager(CryptoProperties properties) {
        return new AutoGenKeyManager(properties);
    }

    @Bean
    @ConditionalOnProperty(name = "crypto.key-source", havingValue = "file")
    @ConditionalOnMissingBean(CryptoKeyManager.class)
    public CryptoKeyManager fileKeyManager(CryptoProperties properties) {
        return new FileKeyManager(properties);
    }

    @Bean
    public CryptoService cryptoService(CryptoKeyManager keyManager) {
        return new BouncyCastleRsaCryptoService(keyManager);
    }
}
