package com.cycads.crypto.helper.util;


import com.cycads.crypto.helper.model.KeyPairData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.NoSuchAlgorithmException;

/**
 * 加密工厂
 */
public class EncryptFactory {

    private static final Logger LOGGER = LoggerFactory.getLogger(EncryptFactory.class);

    private static RsaAlg rsaAlg = new RsaAlg();

    private static KeyPairData keyStrPair;

    static {
        keyStrPair = loadFromFile(); // fixme
    }

    private static KeyPairData loadFromFile() {
        String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAo5Bco4He9w20JLRvjZHbOsceYZ/nLijxfEd0/12b5clG4HEqvr7xPnlwmQbA7JXd95J2tV+rxOa3kK9cC4dn5NVcN+TY2WhT+hVR/XWoFtVIeqJPWQhv5NcfOxZWPyR0IjXXSYV75g6fo2YU9/zVX9bH0uIpit5mZO1mIE4M6Chv8FE2FqWW6oTBi+fqmBXT4bLtFmvPXHTrCP6EE0DwT5IcDMyYqGKB22VPujgrnMthbgSzjmvRIHDzk/1UAMlb8QGQpxHfmzVKliwWyG0mpZw5/EGqZL3KyBvKV3bj22Q1GvqPY3doPYPLKI3UjIb+lGPSI3Fdkz/VhEWhsNFi8wIDAQAB";
        String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCjkFyjgd73DbQktG+Nkds6xx5hn+cuKPF8R3T/XZvlyUbgcSq+vvE+eXCZBsDsld33kna1X6vE5reQr1wLh2fk1Vw35NjZaFP6FVH9dagW1Uh6ok9ZCG/k1x87FlY/JHQiNddJhXvmDp+jZhT3/NVf1sfS4imK3mZk7WYgTgzoKG/wUTYWpZbqhMGL5+qYFdPhsu0Wa89cdOsI/oQTQPBPkhwMzJioYoHbZU+6OCucy2FuBLOOa9EgcPOT/VQAyVvxAZCnEd+bNUqWLBbIbSalnDn8QapkvcrIG8pXduPbZDUa+o9jd2g9g8sojdSMhv6UY9IjcV2TP9WERaGw0WLzAgMBAAECggEAEbUvhQIqmJZIDPs94oFKee6/EsmkK81XS4xUQHtVb/IJCtkloWNRrIuq4t5Qz6xFTNLIqEffHvZCzwFf1ohbzpyXcHOwUw/mRjpoVyeVluyTUreKHfT5tuLf/jPOYDqlmg3jLLysq7z55STy8IrTskhcoi+bA25NfprBsONSUWXhlwc42RPM8Tm8/T70HJqGc8dbVsx6a1VSFlfLTnM0S4jwuSZmwRjy5F4grqrfp7HuwVSDXqpqThWg6tvZr9mJAw8L21JHhgtn5ypMFCYP9jzOW5aHFQ8wwhi/0m4ANpp5oWQzxUqiZvZwQy4EWm1qoXhaUQjLdvL+RSo8gzwdvQKBgQDbkHyb8rdZL2Vh28b69aZC6MFm/PZadRb1pAX7NoXPzWGuh3QzSroX7lgznEiUBeJP+YRGTph7WR1QZtJ4gpzERfUdf+XVrz1jK+kxASG+SVtTMJEMZRTEgHirBj1it7DV94QHj7jYpDYgW6+/KFGNsPICEcJhzR3ye536UDozBwKBgQC+tN4voXmK8vs2hTA9UIuWTStPJIMeEFilQLnQikea6plLLLO550f4S7oOSYy4BhQaOzarkQ0n4LGofJ6zEavApxVpt3Ri9S10t6RAydtzXcJeT7tq0h9Q+yIl6FmQLOgSReJbx1FkJFQvBseAcgrEZtuaiPytf+oZDaC4Sct5tQKBgEPDCdIPTGqn6AAVlglputA3iUjBlT5BmL5iyr3HC/EgD5+PilsyGtC77FixSOz2C+xms14Hb6PR0uw3b4lltgAVHxrlmAckuCtdJ/DJyqIxfY/lEz7iC1DB3XvaxyMqUdcXNpYm0wN5WoMOCOVUCidSjr34wSbx6OYnJJBWJkANAoGAAgi10fY78KJ00XkMMas5Qeoiyx5Nk7WC7IhLMxE2gE1+QxH//LydxOUx39MjABd4gWseQygx5rn7yxtBKhHHLi/aB52gTSnmSTdoNhSxFYLrfswE6LfDA78Z9yOKSQJhm0hJiMcQdCv7BeFhoVoWCVA7iWNqpoMVwRynGTAYTn0CgYEAlbniRXLZMhEccOqrbpEqTvLrbph1Zri8usKxAjRHyU6IdTedYb4pdAdT8jgGoQwNozGli+y4V+7tb2/0j8QuXk6dsr2NZsAVzaNL5jO5xUxQN1jGqx6u5OWB+BK4IkJVwWC+DxLXb2Ozpim5wEB8GH/+aSCMxmmSy3wZeWry3c8=";
        return new KeyPairData(pubKey, priKey);
    }

    /**
     *
     * @return
     */
    public static KeyPairData getKeyPair() {
        if (keyStrPair != null) {
            return keyStrPair;
        }

        try {
            return rsaAlg.genKeyPair();
        } catch (NoSuchAlgorithmException e) {
            LOGGER.warn("获取密钥对失败：{}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 解密
     *
     * @param privateKey
     * @param text
     * @return
     */
    public static String decrypt(String privateKey, String text) {
        return rsaAlg.decrypt(privateKey, text);
    }

}
