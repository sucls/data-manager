package com.cycads.crypto.helper.model;

import lombok.Value;

/**
 * 不可变的密钥对 DTO。
 * <p>
 * 替换可变 {@code KeyStrPair}，密钥以 Base64 编码的 DER 格式存储。
 * 使用 {@link Value} 确保不可变性 — 对安全敏感数据尤为重要。
 * </p>
 */
@Value
public class KeyPairData {

    /** Base64 编码的 RSA 公钥（X.509 DER 格式） */
    String publicKey;

    /** Base64 编码的 RSA 私钥（PKCS#8 DER 格式） */
    String privateKey;
}
