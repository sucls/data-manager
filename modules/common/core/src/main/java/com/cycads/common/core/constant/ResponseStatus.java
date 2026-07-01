package com.cycads.common.core.constant;


/**
 * @author sucl
 * @date 2026/6/30 20:13
 * @since 1.0.0
 */
public enum ResponseStatus {

    SUCCESS("0000", "成功"),

    FAIL("9999", "失败");

    private String code;
    private String message;

    ResponseStatus(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String code(){
        return code;
    }

}
