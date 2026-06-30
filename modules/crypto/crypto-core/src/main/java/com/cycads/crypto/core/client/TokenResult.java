package com.cycads.crypto.core.client;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * Token结果
 */
@Data
public class TokenResult {
    /**
     * 0: 成功,其他失败
     */
    private String status;

    private boolean success;

    private Out data;

    private String message;

    @Data
    public static class Out {
        private String accessToken;
        private Integer expiresIn;
        private String refreshToken;
        private Integer refreshExpiresIn;
        private String tokenType;
    }

    public static TokenResult error(String message) {
        TokenResult result = new TokenResult();
        result.setMessage(message);
        result.setSuccess(false);
        result.setStatus("1");
        return result;
    }
}
