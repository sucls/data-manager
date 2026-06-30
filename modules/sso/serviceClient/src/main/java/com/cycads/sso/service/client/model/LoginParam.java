package com.cycads.sso.service.client.model;


import lombok.Data;

/**
 * 登录参数
 */
@Data
public class LoginParam {

    private String username;
    private String password;
    /**
     * cert 开启签名验证
     */
    private String loginType;

    /**
     * 签名原始数据 base64
     */
    private String plainText;
    /**
     * 签名后数据 base64
     */
    private String signData;

}
