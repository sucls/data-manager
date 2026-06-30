package com.cycads.sso.server.authentication;


import com.cycads.crypto.helper.api.CryptoOperationException;
import com.cycads.crypto.helper.api.CryptoService;
import com.cycads.sso.server.config.SsoProperties;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;

/**
 * 单点登录WebAuthentication提供者
 */
public class SsoWebAuthenticationProvider extends DaoAuthenticationProvider {

    private SsoProperties ssoProperties;
    private final CryptoService cryptoService;

    public SsoWebAuthenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder, SsoProperties ssoProperties, CryptoService cryptoService) {
        super(userDetailsService);
        setPasswordEncoder(passwordEncoder);
        this.ssoProperties = ssoProperties;
        this.cryptoService = cryptoService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (ssoProperties.getEncryptPassword() != null && ssoProperties.getEncryptPassword().booleanValue() &&
                authentication instanceof UsernamePasswordAuthenticationToken authenticationToken) {
            Object details = authentication.getDetails();
            Object credentials = authenticationToken.getCredentials();
            if (details instanceof SsoWebAuthenticationDetailsSource.DefaultWebAuthenticationDetails authenticationDetails) {
                if (!excludePasswordCheckByLoginType(authenticationDetails.getLoginType())) {
                    try {
                        credentials = cryptoService.decrypt(Objects.toString(credentials, ""));
                    } catch (CryptoOperationException e) {
                        throw new BadCredentialsException("用户名或密码错误！", e);
                    }
                    authentication = new UsernamePasswordAuthenticationToken(authenticationToken.getPrincipal(), credentials);
                    ((UsernamePasswordAuthenticationToken) authentication).setDetails(authenticationDetails);
                }
            }
        }
        return super.authenticate(authentication);
    }

    private boolean excludePasswordCheckByLoginType(String loginType) {
        if (loginType == null) {
            return false;
        }
        return ssoProperties.getExcludeCheckByLoginType() != null
                && ArrayUtils.contains(ssoProperties.getExcludeCheckByLoginType().split(","), loginType);
    }

}
