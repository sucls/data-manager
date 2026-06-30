package com.cycads.sso.server.authentication;


import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.util.WebUtils;


/**
 * 单点登录WebAuthentication详情来源
 */
public class SsoWebAuthenticationDetailsSource extends WebAuthenticationDetailsSource {

    @Override
    public WebAuthenticationDetails buildDetails(HttpServletRequest context) {
        DefaultWebAuthenticationDetails webAuthenticationDetails = new DefaultWebAuthenticationDetails(context);
        webAuthenticationDetails.setLoginType(WebUtils.findParameterValue(context, "loginType"));
        return webAuthenticationDetails;
    }

    @Getter
    @Setter
    public static class DefaultWebAuthenticationDetails extends WebAuthenticationDetails {

        private String loginType;

        public DefaultWebAuthenticationDetails(HttpServletRequest request) {
            super(request);
        }

    }
}
