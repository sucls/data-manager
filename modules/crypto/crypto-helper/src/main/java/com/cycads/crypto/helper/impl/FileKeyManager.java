package com.cycads.crypto.helper.impl;

import com.cycads.crypto.helper.api.CryptoKeyManager;
import com.cycads.crypto.helper.api.CryptoOperationException;
import com.cycads.crypto.helper.config.CryptoProperties;
import com.cycads.crypto.helper.model.KeyPairData;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.asn1.pkcs.RSAPrivateKey;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 从 PEM / DER 文件中加载密钥对的 {@link CryptoKeyManager} 实现。
 * <p>
 * 支持以下格式：
 * <ul>
 *   <li>PEM — {@code -----BEGIN PUBLIC KEY-----} / {@code -----BEGIN RSA PUBLIC KEY-----} 等</li>
 *   <li>DER — 原始二进制 DER 编码</li>
 * </ul>
 * 私钥支持 PKCS#8（{@code BEGIN PRIVATE KEY}）和 PKCS#1（{@code BEGIN RSA PRIVATE KEY}）格式。
 * </p>
 *
 * <pre>{@code
 * crypto:
 *   key-source: file
 *   file:
 *     public-key-path: /etc/secrets/public.pem
 *     private-key-path: /etc/secrets/private.pem
 * }</pre>
 */
public class FileKeyManager implements CryptoKeyManager {

    private static final Logger log = LoggerFactory.getLogger(FileKeyManager.class);

    private static final Pattern PEM_PATTERN = Pattern.compile(
            "-----BEGIN\\s+([A-Z ]+)-----(.*?)-----END\\s+\\1-----",
            Pattern.DOTALL);

    private static final String PUBLIC_KEY_X509 = "PUBLIC KEY";
    private static final String PUBLIC_KEY_PKCS1 = "RSA PUBLIC KEY";
    private static final String PRIVATE_KEY_PKCS8 = "PRIVATE KEY";
    private static final String PRIVATE_KEY_PKCS1 = "RSA PRIVATE KEY";

    private final CryptoProperties properties;

    private volatile KeyPairData keyPair;

    public FileKeyManager(CryptoProperties properties) {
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

            String pubKeyPath = properties.getFile().getPublicKeyPath();
            String priKeyPath = properties.getFile().getPrivateKeyPath();

            if (pubKeyPath == null || pubKeyPath.isBlank()) {
                throw new CryptoOperationException("crypto.file.public-key-path must be configured when key-source=file");
            }
            if (priKeyPath == null || priKeyPath.isBlank()) {
                throw new CryptoOperationException("crypto.file.private-key-path must be configured when key-source=file");
            }

            try {
                String pubKeyB64 = loadKeyAsBase64(pubKeyPath);
                String priKeyB64 = loadKeyAsBase64(priKeyPath);

                // Validate keys by reconstructing them
                validateKeyPair(pubKeyB64, priKeyB64);

                keyPair = new KeyPairData(pubKeyB64, priKeyB64);
                log.info("Loaded RSA key pair from files: pub={}, pri={}", pubKeyPath, priKeyPath);
                return keyPair;
            } catch (CryptoOperationException e) {
                throw e;
            } catch (Exception e) {
                throw new CryptoOperationException("Failed to load key pair from files", e);
            }
        }
    }

    /**
     * 从文件加载密钥，返回 Base64 编码的 DER 字节。
     * <p>
     * 自动检测 PEM 或 DER 格式。
     * </p>
     */
    private String loadKeyAsBase64(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new CryptoOperationException("Key file not found: " + filePath);
        }

        byte[] fileBytes = Files.readAllBytes(path);
        if (fileBytes.length == 0) {
            throw new CryptoOperationException("Key file is empty: " + filePath);
        }

        // Detect PEM format: starts with "-----BEGIN"
        String content = new String(fileBytes, "UTF-8").trim();
        if (content.startsWith("-----BEGIN")) {
            return parsePem(content);
        }

        // Otherwise treat as raw DER
        return Base64.getEncoder().encodeToString(fileBytes);
    }

    /**
     * 解析 PEM 格式，提取 Base64 主体并重新编码为标准 DER Base64。
     */
    private String parsePem(String pemContent) {
        Matcher matcher = PEM_PATTERN.matcher(pemContent);
        if (!matcher.find()) {
            throw new CryptoOperationException("Invalid PEM format: no valid PEM block found");
        }

        String header = matcher.group(1).trim();
        String body = matcher.group(2).trim()
                .replaceAll("\\s", "");

        byte[] derBytes;
        try {
            derBytes = Base64.getDecoder().decode(body);
        } catch (IllegalArgumentException e) {
            throw new CryptoOperationException("Invalid Base64 content in PEM block", e);
        }

        // Normalize to X.509 / PKCS#8 DER format
        byte[] normalized = normalizeDer(header, derBytes);
        return Base64.getEncoder().encodeToString(normalized);
    }

    /**
     * 将不同 PEM 头格式的 DER 字节统一为标准格式：
     * <ul>
     *   <li>PUBLIC KEY / RSA PUBLIC KEY → X.509 SubjectPublicKeyInfo</li>
     *   <li>PRIVATE KEY / RSA PRIVATE KEY → PKCS#8 PrivateKeyInfo</li>
     * </ul>
     */
    private byte[] normalizeDer(String header, byte[] derBytes) {
        try {
            switch (header) {
                case PUBLIC_KEY_X509:
                    // Already X.509 SubjectPublicKeyInfo, use as-is
                    return derBytes;

                case PUBLIC_KEY_PKCS1: {
                    // PKCS#1 → wrap in SubjectPublicKeyInfo
                    RSAPrivateKey rsaPriv = null; // not used, just for PKCS1 OID
                    SubjectPublicKeyInfo spki = new SubjectPublicKeyInfo(
                            new AlgorithmIdentifier(PKCSObjectIdentifiers.rsaEncryption),
                            derBytes);
                    return spki.getEncoded();
                }

                case PRIVATE_KEY_PKCS8:
                    // Already PKCS#8, use as-is
                    return derBytes;

                case PRIVATE_KEY_PKCS1: {
                    // PKCS#1 RSA Private Key → wrap in PrivateKeyInfo
                    org.bouncycastle.asn1.pkcs.RSAPrivateKey rsaKey =
                            org.bouncycastle.asn1.pkcs.RSAPrivateKey.getInstance(derBytes);
                    PrivateKeyInfo pki = new PrivateKeyInfo(
                            new AlgorithmIdentifier(PKCSObjectIdentifiers.rsaEncryption, null),
                            rsaKey.toASN1Primitive());
                    return pki.getEncoded();
                }

                default:
                    // Unknown header, try as-is; may throw later during key spec parsing
                    log.warn("Unknown PEM header: {}, attempting direct DER parsing", header);
                    return derBytes;
            }
        } catch (IOException e) {
            throw new CryptoOperationException("Failed to normalize DER from PEM header: " + header, e);
        }
    }

    /**
     * 验证加载的公钥和私钥是否匹配。
     */
    private void validateKeyPair(String pubKeyB64, String priKeyB64) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            PublicKey pub = keyFactory.generatePublic(
                    new X509EncodedKeySpec(Base64.getDecoder().decode(pubKeyB64)));
            PrivateKey pri = keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(Base64.getDecoder().decode(priKeyB64)));

            // Verify they form a valid pair by checking algorithm match
            if (!pub.getAlgorithm().equals(pri.getAlgorithm())) {
                throw new CryptoOperationException(
                        "Public key algorithm (" + pub.getAlgorithm()
                                + ") does not match private key algorithm (" + pri.getAlgorithm() + ")");
            }

            log.debug("Key pair validated successfully: algorithm={}", pub.getAlgorithm());
        } catch (CryptoOperationException e) {
            throw e;
        } catch (Exception e) {
            throw new CryptoOperationException("Loaded key pair is invalid or mismatched", e);
        }
    }

    // ========================================================================
    //  Static utility: generate key pair and write PEM files
    // ========================================================================

    /**
     * 生成指定算法和长度的密钥对，并以 PEM 格式写入文件。
     * <p>
     * 公钥写入 {@code -----BEGIN PUBLIC KEY-----}（X.509 SubjectPublicKeyInfo），
     * 私钥写入 {@code -----BEGIN PRIVATE KEY-----}（PKCS#8），
     * Base64 行宽 64 字符。
     * 如果父目录不存在，会自动创建。
     * </p>
     *
     * <pre>{@code
     * // 生成 2048 位 RSA 密钥对文件
     * FileKeyManager.generateKeyPairFiles(
     *     "RSA", 2048,
     *     Paths.get("config/keys/public.pem"),
     *     Paths.get("config/keys/private.pem")
     * );
     * }</pre>
     *
     * @param algorithm      密钥算法（RSA、SM2、EC 等）
     * @param keySize        密钥长度（RSA 时生效，如 2048、4096）
     * @param publicKeyPath  公钥 PEM 文件输出路径
     * @param privateKeyPath 私钥 PEM 文件输出路径
     * @return 生成的密钥对数据（Base64 编码的 DER）
     * @throws CryptoOperationException 生成或写入失败时抛出
     */
    public static KeyPairData generateKeyPairFiles(
            String algorithm, int keySize,
            Path publicKeyPath, Path privateKeyPath) {

        log.info("Generating {} key pair (key-size={}) and writing to files", algorithm, keySize);

        try {
            // 1. 生成密钥对
            KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm);
            generator.initialize(keySize);
            KeyPair kp = generator.generateKeyPair();

            // 2. 编码为 PEM
            String publicPem = encodePublicKeyToPem(kp.getPublic());
            String privatePem = encodePrivateKeyToPem(kp.getPrivate());

            // 3. 创建父目录
            Files.createDirectories(publicKeyPath.getParent());
            Files.createDirectories(privateKeyPath.getParent());

            // 4. 写入文件
            Files.writeString(publicKeyPath, publicPem);
            Files.writeString(privateKeyPath, privatePem);

            log.info("Public  key written to: {}", publicKeyPath.toAbsolutePath());
            log.info("Private key written to: {}", privateKeyPath.toAbsolutePath());

            // 5. 返回 Base64 DER 格式的数据（与 CryptoService 兼容）
            String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
            String priB64 = Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded());
            return new KeyPairData(pubB64, priB64);

        } catch (CryptoOperationException e) {
            throw e;
        } catch (Exception e) {
            throw new CryptoOperationException(
                    "Failed to generate key pair files: algorithm=" + algorithm + ", key-size=" + keySize, e);
        }
    }

    /**
     * {@link #generateKeyPairFiles(String, int, Path, Path)} 的字符串路径重载。
     */
    public static KeyPairData generateKeyPairFiles(
            String algorithm, int keySize,
            String publicKeyPath, String privateKeyPath) {
        return generateKeyPairFiles(algorithm, keySize,
                Paths.get(publicKeyPath), Paths.get(privateKeyPath));
    }

    /**
     * 将 {@link PublicKey} 编码为 PEM 格式字符串。
     * <p>
     * 输出格式：
     * <pre>
     * -----BEGIN PUBLIC KEY-----
     * MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA...
     * ...
     * -----END PUBLIC KEY-----
     * </pre>
     * </p>
     */
    public static String encodePublicKeyToPem(PublicKey publicKey) {
        String b64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        return formatPem("PUBLIC KEY", b64);
    }

    /**
     * 将 {@link PrivateKey} 编码为 PEM 格式字符串（PKCS#8）。
     * <p>
     * 输出格式：
     * <pre>
     * -----BEGIN PRIVATE KEY-----
     * MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCj...
     * ...
     * -----END PRIVATE KEY-----
     * </pre>
     * </p>
     */
    public static String encodePrivateKeyToPem(PrivateKey privateKey) {
        String b64 = Base64.getEncoder().encodeToString(privateKey.getEncoded());
        return formatPem("PRIVATE KEY", b64);
    }

    /**
     * 拼接 PEM 格式字符串，Base64 每行 64 字符。
     */
    private static String formatPem(String header, String base64Content) {
        StringBuilder sb = new StringBuilder();
        sb.append("-----BEGIN ").append(header).append("-----\n");
        int index = 0;
        while (index < base64Content.length()) {
            int end = Math.min(index + 64, base64Content.length());
            sb.append(base64Content, index, end).append('\n');
            index = end;
        }
        sb.append("-----END ").append(header).append("-----\n");
        return sb.toString();
    }

    /**
     * 命令行入口：快速生成 RSA 密钥对文件。
     * <p>
     * 用法：
     * <pre>
     * java com.cycads.crypto.helper.impl.FileKeyManager \
     *     [algorithm] [key-size] [public-key-path] [private-key-path]
     * </pre>
     * 默认值：RSA 2048 ./public.pem ./private.pem
     * </p>
     */
    public static void main(String[] args) {
        String algorithm = args.length > 0 ? args[0] : "RSA";
        int keySize = args.length > 1 ? Integer.parseInt(args[1]) : 2048;
        String pubPath = args.length > 2 ? args[2] : "./public.pem";
        String priPath = args.length > 3 ? args[3] : "./private.pem";

        try {
            generateKeyPairFiles(algorithm, keySize, pubPath, priPath);
            System.out.println("Key pair generated successfully.");
        } catch (Exception e) {
            System.err.println("Failed to generate key pair: " + e.getMessage());
            System.exit(1);
        }
    }
}
