package com.cycads.crypto.api;

/**
 * EncryptionProcessor
 */
public interface EncryptionProcessor {

    void encode(Object rawData);

    void decode(Object encodeData);

}
