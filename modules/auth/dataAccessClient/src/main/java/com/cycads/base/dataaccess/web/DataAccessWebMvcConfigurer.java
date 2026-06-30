package com.cycads.base.dataaccess.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 数据访问WebMVC配置器
 */
@Configuration
public class DataAccessWebMvcConfigurer implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(dataAccessParamArgumentResolver());
    }

    @Bean
    public DataAccessFinder dataAccessFinder() {
        return new DataAccessFinder();
    }

    @Bean
    public DataAccessParamArgumentResolver dataAccessParamArgumentResolver() {
        return new DataAccessParamArgumentResolver(dataAccessFinder());
    }

}
