package com.cycads.crypto.helper.api;


import com.cycads.crypto.helper.model.KeyPairData;

/**
 * 密钥提供策略接口 — 将密钥的获取与加解密算法逻辑解耦。
 * <p>
 * 可通过配置文件、密钥库（JKS/PKCS12）、HSM 等方式实现。
 * 同一时间只有一个 {@link CryptoKeyManager} Bean 处于活动状态。
 * </p>
 */
public interface CryptoKeyManager {

    /**
     * 加载当前使用的 RSA 密钥对。
     *
     * @return 非空的密钥对
     * @throws CryptoOperationException 密钥加载失败时抛出
     */
    KeyPairData loadKeyPair();
}
