package com.cycads.crypto.helper.util;

import com.cycads.crypto.helper.model.KeyPairData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * RsaAlg
 */
public class RsaAlg {

    private static Logger log = LoggerFactory.getLogger(RsaAlg.class);

    private static final String KEY_ALGORITHM = "RSA";
    private static final int KEY_PAIR_SIZE = 2048;
    /**
     *
     */
    private static final int DEFAULT_CHUNK = 128;

    /**
     * 不大于245
     */
    private static final int DEFAULT_ENCRYPT_CHUNK = 245;
    /**
     * 不大于256，改成其他值时：Decryption error
     */
    private static final int DEFAULT_DECRYPT_CHUNK = 256;

    /**
     * 签名算法：
     * NONEwithRSA
     * MD5withRSA
     * SHA256withRSA
     */
    private static final String SIGN_ALGORITHM = "SHA256withRSA";
    /**
     * 加密算法
     */
    private static final String CIPHER_ALGORITHM = "RSA/ECB/PKCS1Padding";

    public RsaAlg() {

    }

    /**
     * 生成密钥对
     *
     * @return
     * @throws NoSuchAlgorithmException
     */
    public KeyPairData genKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        keyPairGen.initialize(KEY_PAIR_SIZE);
        // 用于生成公钥、私钥的密钥对
        KeyPair keyPair = keyPairGen.generateKeyPair();

        String publicKey = bytesToHex(keyPair.getPublic().getEncoded());
        String privateKey = bytesToHex(keyPair.getPrivate().getEncoded());
        return new KeyPairData(publicKey, privateKey);
    }

    /**
     * 获取公钥
     *
     * @param pubKey base64编码的值 基于KeyPair公钥
     * @return
     */
    private PublicKey getRSAPublicKey(String pubKey) {
        String base64PublicKey = pubKey;
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            KeySpec keySpec = new X509EncodedKeySpec(hexToBytes(base64PublicKey)); //
            PublicKey publicKey = keyFactory.generatePublic(keySpec);
            return publicKey;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取私钥
     *
     * @param priKey base64编码的值 基于KeyPair私钥
     * @return
     */
    private PrivateKey getRSAPrivateKey(String priKey) {
        String base64PrivateKey = priKey;
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
//            Security.addProvider(BouncyCastleProviderSingleton.getInstance());
            KeySpec keySpec = new PKCS8EncodedKeySpec(hexToBytes(base64PrivateKey));
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
            return privateKey;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 通过私钥签名
     *
     * @param priKey 私钥
     * @param data
     * @return
     */
    public String sign(String priKey, byte[] data) {
        PrivateKey privateKey = getRSAPrivateKey(priKey);
        try {
            Signature sig = Signature.getInstance(SIGN_ALGORITHM);
            sig.initSign(privateKey);
            sig.update(data);
            return bytesToHex(sig.sign());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 校验签名
     *
     * @param pubKey 公钥
     * @param data
     * @param sign
     * @return
     */
    public boolean verify(String pubKey, byte[] data, String sign) {
        PublicKey publicKey = getRSAPublicKey(pubKey);
        try {
            Signature sig = Signature.getInstance(SIGN_ALGORITHM);
            sig.initVerify(publicKey);
            sig.update(data);
            return sig.verify(hexToBytes(sign));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 通过公钥加密
     *
     * @param pubKey 公钥
     * @param text
     * @return
     */
    public String encrypt(String pubKey, String text) {
        byte[] codes = text.getBytes();
        PublicKey publicKey = getRSAPublicKey(pubKey);
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);

            int length = codes.length;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int check = 0;
            byte[] cache;
            while (check < length) {
                int chunk = Math.min(DEFAULT_ENCRYPT_CHUNK, length - check);
                cache = cipher.doFinal(codes, check, chunk);
                check += chunk;
                out.write(cache, 0, cache.length);
            }
            return bytesToHex(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 通过私钥解密
     *
     * @param priKey 私钥
     * @param text   加密内容
     * @return
     */
    public String decrypt(String priKey, String text) {
        PrivateKey privateKey = getRSAPrivateKey(priKey);
        try {
            byte[] base64Text = hexToBytes(text);
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);

            int length = base64Text.length;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int check = 0;
            byte[] cache;
            while (check < length) {
                int chunk = Math.min(DEFAULT_DECRYPT_CHUNK, length - check);
                cache = cipher.doFinal(base64Text, check, chunk);
                check += chunk;
                out.write(cache, 0, cache.length);
            }
            return new String(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] hexToBytes(String str) {
        return Base64.getDecoder().decode(str);
    }

    public String bytesToHex(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }


    public static void main(String[] args) throws Exception {
        RsaAlg rsaAlg = new RsaAlg();
        // 设置生产的公钥、私钥
        String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAo5Bco4He9w20JLRvjZHbOsceYZ/nLijxfEd0/12b5clG4HEqvr7xPnlwmQbA7JXd95J2tV+rxOa3kK9cC4dn5NVcN+TY2WhT+hVR/XWoFtVIeqJPWQhv5NcfOxZWPyR0IjXXSYV75g6fo2YU9/zVX9bH0uIpit5mZO1mIE4M6Chv8FE2FqWW6oTBi+fqmBXT4bLtFmvPXHTrCP6EE0DwT5IcDMyYqGKB22VPujgrnMthbgSzjmvRIHDzk/1UAMlb8QGQpxHfmzVKliwWyG0mpZw5/EGqZL3KyBvKV3bj22Q1GvqPY3doPYPLKI3UjIb+lGPSI3Fdkz/VhEWhsNFi8wIDAQAB";
        String privateKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCjkFyjgd73DbQktG+Nkds6xx5hn+cuKPF8R3T/XZvlyUbgcSq+vvE+eXCZBsDsld33kna1X6vE5reQr1wLh2fk1Vw35NjZaFP6FVH9dagW1Uh6ok9ZCG/k1x87FlY/JHQiNddJhXvmDp+jZhT3/NVf1sfS4imK3mZk7WYgTgzoKG/wUTYWpZbqhMGL5+qYFdPhsu0Wa89cdOsI/oQTQPBPkhwMzJioYoHbZU+6OCucy2FuBLOOa9EgcPOT/VQAyVvxAZCnEd+bNUqWLBbIbSalnDn8QapkvcrIG8pXduPbZDUa+o9jd2g9g8sojdSMhv6UY9IjcV2TP9WERaGw0WLzAgMBAAECggEAEbUvhQIqmJZIDPs94oFKee6/EsmkK81XS4xUQHtVb/IJCtkloWNRrIuq4t5Qz6xFTNLIqEffHvZCzwFf1ohbzpyXcHOwUw/mRjpoVyeVluyTUreKHfT5tuLf/jPOYDqlmg3jLLysq7z55STy8IrTskhcoi+bA25NfprBsONSUWXhlwc42RPM8Tm8/T70HJqGc8dbVsx6a1VSFlfLTnM0S4jwuSZmwRjy5F4grqrfp7HuwVSDXqpqThWg6tvZr9mJAw8L21JHhgtn5ypMFCYP9jzOW5aHFQ8wwhi/0m4ANpp5oWQzxUqiZvZwQy4EWm1qoXhaUQjLdvL+RSo8gzwdvQKBgQDbkHyb8rdZL2Vh28b69aZC6MFm/PZadRb1pAX7NoXPzWGuh3QzSroX7lgznEiUBeJP+YRGTph7WR1QZtJ4gpzERfUdf+XVrz1jK+kxASG+SVtTMJEMZRTEgHirBj1it7DV94QHj7jYpDYgW6+/KFGNsPICEcJhzR3ye536UDozBwKBgQC+tN4voXmK8vs2hTA9UIuWTStPJIMeEFilQLnQikea6plLLLO550f4S7oOSYy4BhQaOzarkQ0n4LGofJ6zEavApxVpt3Ri9S10t6RAydtzXcJeT7tq0h9Q+yIl6FmQLOgSReJbx1FkJFQvBseAcgrEZtuaiPytf+oZDaC4Sct5tQKBgEPDCdIPTGqn6AAVlglputA3iUjBlT5BmL5iyr3HC/EgD5+PilsyGtC77FixSOz2C+xms14Hb6PR0uw3b4lltgAVHxrlmAckuCtdJ/DJyqIxfY/lEz7iC1DB3XvaxyMqUdcXNpYm0wN5WoMOCOVUCidSjr34wSbx6OYnJJBWJkANAoGAAgi10fY78KJ00XkMMas5Qeoiyx5Nk7WC7IhLMxE2gE1+QxH//LydxOUx39MjABd4gWseQygx5rn7yxtBKhHHLi/aB52gTSnmSTdoNhSxFYLrfswE6LfDA78Z9yOKSQJhm0hJiMcQdCv7BeFhoVoWCVA7iWNqpoMVwRynGTAYTn0CgYEAlbniRXLZMhEccOqrbpEqTvLrbph1Zri8usKxAjRHyU6IdTedYb4pdAdT8jgGoQwNozGli+y4V+7tb2/0j8QuXk6dsr2NZsAVzaNL5jO5xUxQN1jGqx6u5OWB+BK4IkJVwWC+DxLXb2Ozpim5wEB8GH/+aSCMxmmSy3wZeWry3c8=";

        // 解密
        String content = "J21ihLXd0t3Bjl66qXGFcEuAOHrSgN8OXvvQ+WmrThjCUOao7UilBLD1mvhYdJHaD2JCdpxLe5MftPkltCko6BPYkEg4yrKaJ6h4+FvKcZi6hte4OmBgU7JVit3o4SWs+tGb0G3xAc5Z+xxlVrYosYFn0LVpxqL6/7b4D1yZE1Xqv+CbUYaF3OzdVl4rOmvcLXmnDJ/675yKoNQev/RDut1aXUq52h9eUlVDG1WFLTBndA+g3vpf91CuIWPzy+uPIRfsAGYArR9f1dV+l7n7X6DcCIL8jnjKwHzGS1qA65gqv8rh73p/dWdSXoZAz91fuhtwAdjsoqfD53rf22VJaQ==";
        System.out.println(rsaAlg.decrypt(privateKey, content));

        // 加密
//        System.out.println( rsaAlg.encrypt("abc123") );
    }

    private static void test() throws NoSuchAlgorithmException {
        RsaAlg rsaAlg = new RsaAlg();
        KeyPairData keyStrPair = rsaAlg.genKeyPair();

        System.out.println("公钥：");
        System.out.println("-----BEGIN PUBLIC KEY-----");
        System.out.println(keyStrPair.getPublicKey());
        System.out.println("-----END PUBLIC KEY-----");
        System.out.println("\n");

        System.out.println("私钥：");
        System.out.println("-----BEGIN RSA PRIVATE KEY-----");
        System.out.println(keyStrPair.getPrivateKey());
        System.out.println("-----END RSA PRIVATE KEY-----");
        System.out.println("\n");

        String text = "我是一段待加密内容";
        log.info("待加密内容:{}", text);
        // 进行RSA加密
        String encrypt = rsaAlg.encrypt(keyStrPair.getPublicKey(), text);
        // 打印加密后内容
        log.info("已加密内容:{}", encrypt);
        // 进行RSA解密
        String decrypt = rsaAlg.decrypt(keyStrPair.getPrivateKey(), encrypt);
        // 打印解密后内容
        log.info("解密后内容:{}", decrypt);

        String data = "我是一段需要签名的数据";
        log.info("待签名数据：{}", data);
        String signature = rsaAlg.sign(keyStrPair.getPrivateKey(), data.getBytes());
        log.info("签名：{}", signature);
        boolean result = rsaAlg.verify(keyStrPair.getPublicKey(), data.getBytes(), signature);
        log.info("签名验证：{}", result);
    }
}
