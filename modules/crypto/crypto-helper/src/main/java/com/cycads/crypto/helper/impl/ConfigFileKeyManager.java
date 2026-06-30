package com.cycads.crypto.helper.impl;

import com.cycads.crypto.helper.api.CryptoKeyManager;
import com.cycads.crypto.helper.api.CryptoOperationException;
import com.cycads.crypto.helper.config.CryptoProperties;
import com.cycads.crypto.helper.model.KeyPairData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 从 {@code crypto.rsa.*} 配置项中读取 Base64 密钥的 {@link CryptoKeyManager} 实现。
 * <p>
 * 要求 {@code public-key} 和 {@code private-key} 均非空。
 * 如需自动生成密钥，请使用 {@code key-source: auto}；如需从文件加载，请使用 {@code key-source: file}。
 * </p>
 */
public class ConfigFileKeyManager implements CryptoKeyManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigFileKeyManager.class);

    private final CryptoProperties properties;

    private volatile KeyPairData keyPair;

    public ConfigFileKeyManager(CryptoProperties properties) {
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

            String pubKey = properties.getRsa().getPublicKey();
            String priKey = properties.getRsa().getPrivateKey();

            if (pubKey == null || pubKey.isBlank()) {
                throw new CryptoOperationException(
                        "crypto.rsa.public-key is not configured. Set key-source=auto to auto-generate, " +
                                "or key-source=file to load from file.");
            }
            if (priKey == null || priKey.isBlank()) {
                throw new CryptoOperationException(
                        "crypto.rsa.private-key is not configured. Set key-source=auto to auto-generate, " +
                                "or key-source=file to load from file.");
            }

            log.debug("Loading RSA key pair from configuration");
            keyPair = new KeyPairData(pubKey.trim(), priKey.trim());
            return keyPair;
        }
    }
}
