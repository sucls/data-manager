package com.cycads.crypto.helper.impl;

import com.cycads.crypto.helper.api.CryptoKeyManager;
import com.cycads.crypto.helper.api.CryptoOperationException;
import com.cycads.crypto.helper.config.CryptoProperties;
import com.cycads.crypto.helper.model.KeyPairData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.KeyPairGenerator;
import java.util.Base64;

/**
 * 自动生成密钥对的 {@link CryptoKeyManager} 实现。
 * <p>
 * 根据 {@code crypto.auto.algorithm} 和 {@code crypto.auto.key-size} 配置，
 * 在首次调用时生成指定算法和长度的密钥对并缓存。
 * 适用于开发环境或无需持久化密钥的场景。
 * </p>
 *
 * <pre>{@code
 * crypto:
 *   key-source: auto
 *   auto:
 *     algorithm: RSA    # 支持 RSA、SM2 等
 *     key-size: 2048    # RSA 时生效
 * }</pre>
 */
public class AutoGenKeyManager implements CryptoKeyManager {

    private static final Logger log = LoggerFactory.getLogger(AutoGenKeyManager.class);

    private final CryptoProperties properties;

    private volatile KeyPairData keyPair;

    public AutoGenKeyManager(CryptoProperties properties) {
        this.properties = properties;
    }

    @Override
    public KeyPairData loadKeyPair() {
        if (keyPair != null) {
            return keyPair;
        }

        synchronized (this) {
            if (keyPair != null) {
                return keyPair;
            }
            keyPair = generateKeyPair();
            return keyPair;
        }
    }

    private KeyPairData generateKeyPair() {
        String algorithm = properties.getAuto().getAlgorithm();
        int keySize = properties.getAuto().getKeySize();

        if (algorithm == null || algorithm.isBlank()) {
            algorithm = "RSA";
        }

        try {
            log.info("Auto-generating {} key pair with key size {}", algorithm, keySize);

            KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm);
            generator.initialize(keySize);
            java.security.KeyPair kp = generator.generateKeyPair();

            String pubKey = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
            String priKey = Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded());

            log.info("=== Auto-generated key pair (algorithm={}, key-size={}) ===", algorithm, keySize);
            log.info("crypto.rsa.public-key={}", pubKey);
            log.info("crypto.rsa.private-key={}", priKey);
            log.info("=== End of auto-generated key pair ===");

            return new KeyPairData(pubKey, priKey);
        } catch (Exception e) {
            throw new CryptoOperationException(
                    "Failed to auto-generate key pair: algorithm=" + algorithm + ", key-size=" + keySize, e);
        }
    }
}
