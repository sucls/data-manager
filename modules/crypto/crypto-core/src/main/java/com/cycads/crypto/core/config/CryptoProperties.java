package com.cycads.crypto.core.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 加密属性
 */
@Data
@ConfigurationProperties(prefix = "crypto.service")
public class CryptoProperties {

    /**
     * 服务
     */
    private String baseUrl;

    /**
     * 获取token
     */
    private String tokenUrl;

    /**
     * 是否支持密码服务
     */
    private Boolean supportPassword = true;

    /**
     * token缓存时间秒
     */
    private Integer TokenTimeout = 500;

    /**
     * 租户标识@应用标识
     */
    private String username;
    private String password;


    /**
     * 密码相关
     */
    private Cipher cipher = new Cipher();
    /**
     * 签名相关
     */
    private Signature signature = new Signature();
    /**
     * HMAC相关
     */
    private Hmac hmac = new Hmac();
    /**
     * APP签名服务
     */
    private App app = new App();
    /**
     * 登录签名服务
     */
    private Login login = new Login();
    /**
     * 随机数服务
     */
    private Random random = new Random();

    @Data
    public static class Cipher {

    }

    @Data
    public static class Signature {

    }

    @Data
    public static class Hmac {

    }

    @Data
    public static class App {

    }

    @Data
    public static class Login {

    }

    @Data
    public static class Random {

    }
}
