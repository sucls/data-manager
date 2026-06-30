package com.cycads.crypto.core.client;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 数据结果
 */
@Data
public class DataResult {

    /**
     * 加、解密后的Base64
     */
    @Getter
    @Setter
    public static class Result extends BaseResult {
        private Out result;

        @Getter
        @Setter
        public static class Out {
            private String outData;
        }

        public static Result error(String message) {
            Result dataResult = new Result();
            dataResult.failure(message);
            return dataResult;
        }
    }

    /**
     * 签名结果
     */
    @Getter
    @Setter
    public static class SignResult extends BaseResult {

        private Out result;

        public boolean verified() {
            return result != null && result.getVerifyResult() != null && result.getVerifyResult().booleanValue();
        }

        @Getter
        @Setter
        public static class Out {
            private Boolean verifyResult;
        }

        public static SignResult error(String message) {
            SignResult dataResult = new SignResult();
            dataResult.failure(message);
            return dataResult;
        }
    }


    /**
     *
     */
    @Getter
    @Setter
    public static class HmacResult extends BaseResult {

        private Out result;

        @Getter
        @Setter
        public static class Out {
            private String keyId;
        }

        public static HmacResult error(String message) {
            HmacResult dataResult = new HmacResult();
            dataResult.failure(message);
            return dataResult;
        }

    }

    @Getter
    @Setter
    public static class EccResult extends BaseResult {

        private Out result;

        @Getter
        @Setter
        public static class Out {
            private String signature;
        }

        public static EccResult error(String message) {
            EccResult dataResult = new EccResult();
            dataResult.failure(message);
            return dataResult;
        }

    }

}
