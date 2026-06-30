package com.cycads.crypto.web;

import com.cycads.crypto.core.client.CryptoServiceClient;
import com.cycads.crypto.core.client.DataResult;
import com.cycads.crypto.web.sign.SignatureRandomFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration("crypto.web.config")
public class ModuleConfig {

    /**
     * 签名相关的随机数生成过滤器
     *
     * @param cryptoServiceClient
     * @return
     */
    @ConditionalOnProperty(value = "sso.login-sign-check", havingValue = "true", matchIfMissing = false)
    @Bean
    public FilterRegistrationBean signatureRandomFilter(CryptoServiceClient cryptoServiceClient) {
        FilterRegistrationBean filterRegistrationBean = new FilterRegistrationBean();
        SignatureRandomFilter signatureRandomFilter = new SignatureRandomFilter();
//        signatureRandomFilter.setRandomGenerator(()->{
//            DataResult.Result singRandom = cryptoServiceClient.getSingRandom();
//            if( singRandom.isSuccess() ){
//                return singRandom.getResult().getOutData();
//            }
//            return null;
//        });
        filterRegistrationBean.setFilter(signatureRandomFilter);
        return filterRegistrationBean;
    }

}
