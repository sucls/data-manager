package com.cycads.sso.server.config;


import com.cycads.crypto.common.PasswordEncoderFactory;
import com.cycads.security.common.HttpSecurityConfigure;
import com.cycads.crypto.helper.api.CryptoService;
import com.cycads.security.principal.UserPrincipal;
import com.cycads.security.principal.adapter.service.CompositeUserPrincipalUserDetailsService;
import com.cycads.sso.server.authentication.GenericAuthenticationFailureHandler;
import com.cycads.sso.server.authentication.SsoWebAuthenticationDetailsSource;
import com.cycads.sso.server.authentication.SsoWebAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.web.filter.ForwardedHeaderFilter;

import java.util.List;

@EnableWebSecurity
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    private final SsoProperties ssoProperties;
    private List<HttpSecurityConfigure> httpSecurityConfigures;

    public SecurityConfig(SsoProperties ssoProperties) {
        this.ssoProperties = ssoProperties;
    }

    @Autowired(required = false)
    public void setHttpSecurityConfigures(List<HttpSecurityConfigure> httpSecurityConfigures) {
        this.httpSecurityConfigures = httpSecurityConfigures;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
            throws Exception {

        if (httpSecurityConfigures != null && !httpSecurityConfigures.isEmpty()) {
            for (HttpSecurityConfigure config : httpSecurityConfigures) {
                config.configure(http);
            }
        }

        http
                .oauth2AuthorizationServer((authorizationServer) -> {
                    http.securityMatcher(authorizationServer.getEndpointsMatcher());
                    authorizationServer
                            .oidc(Customizer.withDefaults());	// Enable OpenID Connect 1.0
                })
                .authorizeHttpRequests((authorize) ->
                        authorize
                                .anyRequest().authenticated()
                )
                // Redirect to the login page when not authenticated from the
                // authorization endpoint
                .exceptionHandling((exceptions) -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http)
            throws Exception {
        if (httpSecurityConfigures != null && !httpSecurityConfigures.isEmpty()) {
            for (HttpSecurityConfigure config : httpSecurityConfigures) {
                config.configure(http);
            }
        }
        http
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers("/login", "/static/**", "/vcode", "/.well-known/openid-configuration", "/favicon.ico").permitAll()
                        .anyRequest().authenticated()
                )
                // Form login handles the redirect to the login page from the
                // authorization server filter chain
                .formLogin(config -> {
                    config.loginPage("/login")
                            .loginProcessingUrl("/login")
                            .failureHandler(new GenericAuthenticationFailureHandler("/login?error"))
                            .authenticationDetailsSource(new SsoWebAuthenticationDetailsSource())
                    ;
                })
//                .requestCache(RequestCacheConfigurer::disable)
                .sessionManagement(it ->
                        it.enableSessionUrlRewriting(true).sessionFixation()
                )
        ;

        return http.build();
    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService() {
        return new InMemoryOAuth2AuthorizationConsentService();
    }

    @Bean
    AuthenticationProvider authenticationProvider(CompositeUserPrincipalUserDetailsService compositeUserPrincipalUserDetailsService, CryptoService cryptoService) {
        PasswordEncoder encoder = PasswordEncoderFactory.getPasswordEncoder();
        return new SsoWebAuthenticationProvider(compositeUserPrincipalUserDetailsService, encoder, ssoProperties, cryptoService);
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return (context) -> {
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                var principal = context.getPrincipal();
                JwtClaimsSet.Builder claims = context.getClaims();
                if (principal instanceof UsernamePasswordAuthenticationToken unameToken) {
                    if (unameToken.getPrincipal() instanceof UserPrincipal userPrincipal) {
                        claims.claims(map->{
                            map.putAll( userPrincipal.getUserConfig() );
                        });
                    }
                } else {
                    // 系统API调用
                    claims.claim("clientId", principal.getName())
                            .claim("clientName", "api-caller")
                            .claim("userType", "client")
                    ;
                }
            }
        };
    }

    @Bean
    public FilterRegistrationBean<ForwardedHeaderFilter> forwardedHeaderFilter() {
        ForwardedHeaderFilter filter = new ForwardedHeaderFilter();
        FilterRegistrationBean<ForwardedHeaderFilter> registration = new FilterRegistrationBean(filter);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
