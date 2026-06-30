package com.cycads.crypto.api;

/**
 * 可加密数据接口
 */
public interface EncodeAble {

    /**
     * 原始数据
     *
     * @return
     */
    String getDecodeValue();

    /**
     * 回填已加密数据
     *
     * @param encodeValue
     */
    void setEncodeValue(String encodeValue);

    /**
     * 加密数据的hash值
     *
     * @param dataHash
     */
    void setDataHash(String dataHash);

}
