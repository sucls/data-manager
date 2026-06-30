package com.cycads.crypto.api;

/**
 * 可解密数据接口
 */
public interface DecodeAble {

    /**
     * 已加密数据
     *
     * @return
     */
    String getEncodeValue();

    /**
     * 设置解密后的数据
     *
     * @param rawData
     */
    void setDecodeValue(String rawData);
}
