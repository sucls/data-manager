package com.cycads.sso.resource;

import com.cycads.security.common.HttpSecurityConfigure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * OAuth2 资源服务器配置
 */
@EnableWebSecurity
@Configuration
public class ResourceServerConfig {

    private List<HttpSecurityConfigure> httpSecurityConfigures;

    @Autowired(required = false)
    public ResourceServerConfig(List<HttpSecurityConfigure> httpSecurityConfigures) {
        this.httpSecurityConfigures = httpSecurityConfigures;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        if( httpSecurityConfigures != null && httpSecurityConfigures.size() > 0 ){
            httpSecurityConfigures.forEach(config-> config.configure(http));
        }

        http
                .authorizeHttpRequests((authorize) ->
                        authorize.requestMatchers("/swagger-ui/**", "/*/api-docs/**", "/actuator/**", "/swagger-ui.html").permitAll()
                                .anyRequest().authenticated()
                )
                .oauth2ResourceServer((oauth2) -> oauth2.jwt(withDefaults()))
                //
                .csrf((csrf) -> csrf.disable())
        ;
        return http.build();
    }

}
