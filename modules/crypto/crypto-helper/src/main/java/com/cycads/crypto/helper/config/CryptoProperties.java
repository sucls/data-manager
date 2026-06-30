package com.cycads.crypto.helper.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 加密配置属性，绑定 {@code crypto.*} 前缀。
 * <p>
 * 支持三种密钥来源策略，通过 {@link #keySource} 切换：
 * <ul>
 *   <li>{@code config}（默认）— 从配置文件的 {@code crypto.rsa.*} 直接读取 Base64 密钥</li>
 *   <li>{@code auto} — 根据 {@code crypto.auto.*} 配置自动生成密钥对（开发环境便捷模式）</li>
 *   <li>{@code file} — 从 {@code crypto.file.*} 指定的 PEM/DER 文件中加载密钥</li>
 * </ul>
 * </p>
 */
@Data
@ConfigurationProperties(prefix = "crypto")
public class CryptoProperties {

    /**
     * 密钥来源策略：{@code config}（默认）、{@code auto} 或 {@code file}。
     */
    private String keySource = "config";

    /**
     * RSA 密钥配置（{@code key-source = config} 时生效）。
     */
    private Rsa rsa = new Rsa();

    /**
     * 自动生成密钥配置（{@code key-source = auto} 时生效）。
     */
    private Auto auto = new Auto();

    /**
     * 文件密钥配置（{@code key-source = file} 时生效）。
     */
    private FileConfig file = new FileConfig();

    /**
     * 密钥库配置（预留，暂未实现）。
     */
    private Keystore keystore = new Keystore();

    @Data
    public static class Rsa {
        /** Base64 编码的 RSA 公钥（X.509 DER 格式） */
        private String publicKey;
        /** Base64 编码的 RSA 私钥（PKCS#8 DER 格式） */
        private String privateKey;
    }

    @Data
    public static class Auto {
        /** 密钥算法，支持 RSA、SM2 等（默认 RSA） */
        private String algorithm = "RSA";
        /** 密钥长度（RSA 时生效，如 2048、4096） */
        private int keySize = 2048;
    }

    @Data
    public static class FileConfig {
        /** PEM 或 DER 格式的公钥文件路径（支持 BEGIN PUBLIC KEY / BEGIN RSA PUBLIC KEY） */
        private String publicKeyPath;
        /** PEM 或 DER 格式的私钥文件路径（支持 BEGIN PRIVATE KEY / BEGIN RSA PRIVATE KEY） */
        private String privateKeyPath;
    }

    @Data
    public static class Keystore {
        private String path;
        private String password;
        private String type = "PKCS12";
        private String alias = "sso";
    }
}
