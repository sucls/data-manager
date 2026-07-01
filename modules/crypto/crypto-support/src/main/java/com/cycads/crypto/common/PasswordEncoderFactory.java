package com.cycads.crypto.common;


import com.cycads.crypto.core.client.CryptoServiceClient;
import com.cycads.crypto.core.client.DataResult;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * PasswordEncoder工厂
 */
@Component
public class PasswordEncoderFactory implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(PasswordEncoderFactory.class);

    private static PasswordEncoderFactory instance;

    @Resource
    private CryptoServiceClient cryptoServiceClient;

    static Map<String, PasswordEncoder> customEncoders = new HashMap<>();

    static {
        loadPasswordEncoders();
    }

    private static void loadPasswordEncoders() {

    }

    /**
     *
     * @return
     */
    public static PasswordEncoder getPasswordEncoder() {
        return instance.createPasswordEncoder();
    }

    private PasswordEncoder createPasswordEncoder() {
        return createDelegatingPasswordEncoder();
    }

    /**
     *
     * @return
     */
    public PasswordEncoder createDelegatingPasswordEncoder() {
        String encodingId = "bcrypt";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        //
        encoders.putAll(customEncoders);

        Map customEncoders = loadCustomPasswordEncoders();
        if (!customEncoders.isEmpty()) {
            encoders.putAll(customEncoders);
        }

        encoders.put("bcrypt", new BCryptPasswordEncoder());
        encoders.put("ldap", new org.springframework.security.crypto.password.LdapShaPasswordEncoder());
        encoders.put("MD4", new org.springframework.security.crypto.password.Md4PasswordEncoder());
        encoders.put("MD5", new org.springframework.security.crypto.password.MessageDigestPasswordEncoder("MD5"));
        encoders.put("noop", org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance());
        encoders.put("pbkdf2", Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_5());
        encoders.put("pbkdf2@SpringSecurity_v5_8", Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        encoders.put("scrypt", SCryptPasswordEncoder.defaultsForSpringSecurity_v4_1());
        encoders.put("scrypt@SpringSecurity_v5_8", SCryptPasswordEncoder.defaultsForSpringSecurity_v5_8());
        encoders.put("SHA-1", new org.springframework.security.crypto.password.MessageDigestPasswordEncoder("SHA-1"));
        encoders.put("SHA-256",
                new org.springframework.security.crypto.password.MessageDigestPasswordEncoder("SHA-256"));
        encoders.put("sha256", new org.springframework.security.crypto.password.StandardPasswordEncoder());
        encoders.put("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2());
        encoders.put("argon2@SpringSecurity_v5_8", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        return new DelegatingPasswordEncoder(encodingId, encoders);
    }

    /**
     *
     * @return
     */
    private Map<String, ? extends PasswordEncoder> loadCustomPasswordEncoders() {
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        if (cryptoServiceClient != null) {
            encoders.put(cryptoServiceClient.getEncodingId(), new PasswordEncoder() {
                @Override
                public String encode(CharSequence rawPassword) {
                    DataResult.Result encrypt = cryptoServiceClient.encrypt(Base64.getEncoder().encodeToString(rawPassword.toString().getBytes()));
                    log.info("密码加密结果：{}", encrypt);
                    if (!encrypt.isSuccess()) {
                        throw new RuntimeException(String.format("密码加密失败：" + encrypt.getMessage()));
                    }
                    return encrypt.getResult().getOutData();
                }

                @Override
                public boolean matches(CharSequence rawPassword, String encodedPassword) {
                    String encode = encode(rawPassword);
                    return Strings.CS.equals(encode, encodedPassword);
                }
            });
        }
        return encoders;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        instance = this;
    }

    public static void main(String[] args) {
        PasswordEncoderFactory.instance = new PasswordEncoderFactory();
        PasswordEncoder passwordEncoder = PasswordEncoderFactory.getPasswordEncoder();
        System.out.println( passwordEncoder.encode("123456") );
    }
}
