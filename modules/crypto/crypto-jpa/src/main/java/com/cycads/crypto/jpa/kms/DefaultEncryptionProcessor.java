package com.cycads.crypto.jpa.kms;


import com.cycads.crypto.api.DecodeAble;
import com.cycads.crypto.api.EncodeAble;
import com.cycads.crypto.api.EncryptionProcessor;
import com.cycads.crypto.core.client.CryptoServiceClient;
import com.cycads.crypto.core.client.DataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * DefaultEncryptionProcessor
 */
@Component("encryption-default")
public class DefaultEncryptionProcessor implements EncryptionProcessor {

    private static final Logger log = LoggerFactory.getLogger(DefaultEncryptionProcessor.class);

    public static final String ENCODE_VALUE_AND_HASH_DELIMITER = ",,,";

    private CryptoServiceClient client;

    public DefaultEncryptionProcessor(CryptoServiceClient client) {
        this.client = client;
    }

    /**
     * 加密
     *
     * @param rawData
     */
    @Override
    public void encode(Object rawData) {
        if (rawData instanceof EncodeAble data) {
            String decodeDataString = data.getDecodeValue();
            DataResult.Result encryptResult = client.encrypt(Base64.getEncoder().encodeToString(decodeDataString.getBytes(StandardCharsets.UTF_8)));
            if (!encryptResult.isSuccess()) {
                log.error("加密失败:{}", encryptResult.getMessage());
                return;
            }
            data.setEncodeValue(encryptResult.getResult().getOutData());
            // 签名
            String sign = DigestUtils.md5DigestAsHex(decodeDataString.getBytes(StandardCharsets.UTF_8));
            data.setDataHash(sign);
        }
    }

    /**
     * 解密
     *
     * @param encodeData
     */
    @Override
    public void decode(Object encodeData) {
        if (encodeData instanceof DecodeAble data) {
            String encodeDataString = data.getEncodeValue();
            if (encodeDataString != null && encodeDataString.contains(ENCODE_VALUE_AND_HASH_DELIMITER)) {
                String[] encodeValue = encodeDataString.split(ENCODE_VALUE_AND_HASH_DELIMITER);
                DataResult.Result decryptResult = client.decrypt(encodeValue[0]);
                if (!decryptResult.isSuccess()) {
                    log.error("解密失败:{}", decryptResult.getMessage());
                    return;
                }

                String rawData = new String(Base64.getDecoder().decode(decryptResult.getResult().getOutData()));
                String sign = DigestUtils.md5DigestAsHex(rawData.getBytes(StandardCharsets.UTF_8));
                if (!sign.equals(encodeValue[1])) {
                    log.error("加密数据，签名部分验证失败");
                    return;
                }
                data.setDecodeValue(rawData);
            }
        }
    }
}
