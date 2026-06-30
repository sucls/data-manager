package com.cycads.crypto.jpa.kms;


import com.cycads.crypto.api.SignatureProcessor;
import com.cycads.crypto.core.client.CryptoServiceClient;
import com.cycads.crypto.core.client.DataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Objects;

/**
 * Default签名Processor
 */
@Component("signature-default")
public class DefaultSignatureProcessor implements SignatureProcessor {

    private static final Logger log = LoggerFactory.getLogger(DefaultSignatureProcessor.class);

    private CryptoServiceClient client;

    public DefaultSignatureProcessor(CryptoServiceClient client) {
        this.client = client;
    }

    @Override
    public String sign(Object data) {
        String strData = Objects.toString(data, null);
        if (strData == null) {
            return null;
        }

        String base64Data = Base64.getEncoder().encodeToString(strData.getBytes());
        DataResult.Result resultDataResult = client.genHmacValue(base64Data);
        if (!resultDataResult.isSuccess()) {
            log.warn("数据[{}]签名失败：{}", data, resultDataResult.getMessage());
            return null;
        }
        return resultDataResult.getResult().getOutData();
    }
}
