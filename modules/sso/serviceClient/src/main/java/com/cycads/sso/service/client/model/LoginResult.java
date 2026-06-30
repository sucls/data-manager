package com.cycads.sso.service.client.model;


import lombok.Data;

/**
 * 登录结果
 */
@Data
public class LoginResult<T> {

    private static final String SUCCESS = "000";
    private static final String ERROR = "999";

    private String code;

    private String message;

    private T data;

    public boolean successful() {
        return SUCCESS.equals(code);
    }

    /**
     *
     * @param data
     * @param <T>
     * @return
     */
    public static <T> LoginResult success(T data) {
        LoginResult loginResult = new LoginResult();
        loginResult.setCode(SUCCESS);
        loginResult.setData(data);
        return loginResult;
    }

    /**
     *
     * @param code
     * @param message
     * @return
     */
    public static LoginResult fail(String message) {
        LoginResult loginResult = new LoginResult();
        loginResult.setCode(ERROR);
        loginResult.setMessage(message);
        return loginResult;
    }

}
