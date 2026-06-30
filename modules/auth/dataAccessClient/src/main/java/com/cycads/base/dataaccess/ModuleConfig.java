package com.cycads.base.dataaccess;

import com.cycads.base.dataaccess.web.DataAccessClientDelegate;
import com.cycads.base.dataaccess.web.DataAccessWebMvcConfigurer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration("base.dataaccess.client.config")
@Import({DataAccessWebMvcConfigurer.class})
@EnableFeignClients(basePackages = {"com.cycads.base.dataaccess.client"})
public class ModuleConfig {

    @Bean
    public DataAccessClientDelegate dataAccessDelegate(){
        return new DataAccessClientDelegate();
    }

}
