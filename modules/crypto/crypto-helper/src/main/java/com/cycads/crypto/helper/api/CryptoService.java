package com.cycads.crypto.helper.api;


import com.cycads.crypto.helper.model.KeyPairData;

/**
 * 核心加密服务接口 — SSO 服务端所有加解密操作的统一入口。
 * <p>
 * 密钥由 {@link CryptoKeyManager} 统一管理，调用方无需关心密钥来源。
 * 该接口设计为算法无关，当前实现为 RSA，可扩展为 SM2 等其他非对称算法。
 * </p>
 */
public interface CryptoService {

    /**
     * 使用当前密钥对中的公钥加密明文。
     *
     * @param plainText 明文
     * @return Base64 编码的密文
     */
    String encrypt(String plainText);

    /**
     * 使用当前密钥对中的私钥解密 Base64 编码的密文。
     *
     * @param cipherText Base64 编码的密文
     * @return 解密后的明文字符串
     */
    String decrypt(String cipherText);

    /**
     * 使用当前密钥对中的私钥对数据进行签名。
     *
     * @param data 待签名数据
     * @return Base64 编码的签名值
     */
    String sign(byte[] data);

    /**
     * 使用当前密钥对中的公钥验证签名。
     *
     * @param data      原始数据
     * @param signature Base64 编码的签名值
     * @return 签名是否有效
     */
    boolean verify(byte[] data, String signature);

    /**
     * 获取当前使用的密钥对（Base64 编码的 DER 格式）。
     * 用于登录页面分发公钥供前端加密使用。
     *
     * @return 密钥对 DTO
     */
    KeyPairData getKeyPair();
}
