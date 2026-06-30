package com.cycads.crypto.helper.impl;


import com.cycads.crypto.helper.api.CryptoKeyManager;
import com.cycads.crypto.helper.api.CryptoOperationException;
import com.cycads.crypto.helper.api.CryptoService;
import com.cycads.crypto.helper.model.KeyPairData;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 基于 BouncyCastle 的 RSA 加密服务实现。
 * <p>
 * 使用 RSA/ECB/PKCS1Padding 进行加解密，SHA256withRSA 进行签名/验签。
 * 密钥由 {@link CryptoKeyManager} 统一管理。
 * </p>
 */
public class BouncyCastleRsaCryptoService implements CryptoService {

    private static final Logger log = LoggerFactory.getLogger(BouncyCastleRsaCryptoService.class);

    private static final String KEY_ALGORITHM = "RSA";
    private static final int KEY_PAIR_SIZE = 2048;

    private static final String SIGN_ALGORITHM = "SHA256withRSA";
    private static final String CIPHER_ALGORITHM = "RSA/ECB/PKCS1Padding";

    /** RSA 2048 + PKCS1Padding 单次加密最大字节数 = 2048/8 - 11 */
    private static final int ENCRYPT_CHUNK = 245;
    /** RSA 2048 单次解密输入字节数 = 2048/8 */
    private static final int DECRYPT_CHUNK = 256;

    private final CryptoKeyManager keyManager;
    private final SecureRandom secureRandom = new SecureRandom();

    private volatile KeyPairData cachedKeyPair;

    static {
        Security.addProvider(new BouncyCastleProvider());
        log.debug("BouncyCastle provider registered");
    }

    public BouncyCastleRsaCryptoService(CryptoKeyManager keyManager) {
        this.keyManager = keyManager;
    }

    @Override
    public String encrypt(String plainText) {
        byte[] data = plainText.getBytes();
        PublicKey publicKey = resolvePublicKey();
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey, secureRandom);

            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                int offset = 0;
                while (offset < data.length) {
                    int chunk = Math.min(ENCRYPT_CHUNK, data.length - offset);
                    byte[] encrypted = cipher.doFinal(data, offset, chunk);
                    out.write(encrypted);
                    offset += chunk;
                }
                return base64Encode(out.toByteArray());
            }
        } catch (Exception e) {
            throw new CryptoOperationException("RSA encryption failed", e);
        }
    }

    @Override
    public String decrypt(String cipherText) {
        byte[] data = base64Decode(cipherText);
        PrivateKey privateKey = resolvePrivateKey();
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);

            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                int offset = 0;
                while (offset < data.length) {
                    int chunk = Math.min(DECRYPT_CHUNK, data.length - offset);
                    byte[] decrypted = cipher.doFinal(data, offset, chunk);
                    out.write(decrypted);
                    offset += chunk;
                }
                return out.toString();
            }
        } catch (Exception e) {
            throw new CryptoOperationException("RSA decryption failed", e);
        }
    }

    @Override
    public String sign(byte[] data) {
        PrivateKey privateKey = resolvePrivateKey();
        try {
            Signature sig = Signature.getInstance(SIGN_ALGORITHM);
            sig.initSign(privateKey);
            sig.update(data);
            return base64Encode(sig.sign());
        } catch (Exception e) {
            throw new CryptoOperationException("RSA signing failed", e);
        }
    }

    @Override
    public boolean verify(byte[] data, String signature) {
        PublicKey publicKey = resolvePublicKey();
        try {
            Signature sig = Signature.getInstance(SIGN_ALGORITHM);
            sig.initVerify(publicKey);
            sig.update(data);
            return sig.verify(base64Decode(signature));
        } catch (Exception e) {
            throw new CryptoOperationException("RSA signature verification failed", e);
        }
    }

    @Override
    public KeyPairData getKeyPair() {
        if (cachedKeyPair == null) {
            synchronized (this) {
                if (cachedKeyPair == null) {
                    cachedKeyPair = keyManager.loadKeyPair();
                }
            }
        }
        return cachedKeyPair;
    }

    private PublicKey resolvePublicKey() {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            return keyFactory.generatePublic(new X509EncodedKeySpec(base64Decode(getKeyPair().getPublicKey())));
        } catch (Exception e) {
            throw new CryptoOperationException("Failed to resolve RSA public key", e);
        }
    }

    private PrivateKey resolvePrivateKey() {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(base64Decode(getKeyPair().getPrivateKey())));
        } catch (Exception e) {
            throw new CryptoOperationException("Failed to resolve RSA private key", e);
        }
    }

    private static String base64Encode(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    private static byte[] base64Decode(String str) {
        return Base64.getDecoder().decode(str);
    }
}
