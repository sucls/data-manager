package com.cycads.crypto.core.client;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 基础结果
 */
@Data
public class BaseResult<T> {

    private String status;

    private String code;

    private String message;

    public boolean isSuccess() {
        return "0".equals(this.code);
    }

    protected void failure(String message) {
        this.setMessage(message);
        this.setStatus("1");
    }

}
