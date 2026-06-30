package com.cycads.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

/**
 * 全局 TokenRelay Servlet Filter。
 * <p>
 * Spring Cloud Gateway Server MVC 不支持 YAML 的 {@code default-filters}，
 * 因此通过 Servlet Filter 在网关路由前统一把当前登录用户的 OAuth2 access_token
 * 写入 {@code Authorization} 请求头，实现对所有下游子服务的 TokenRelay。
 */
@Order(1)
@RequiredArgsConstructor
public class WebMvcTokenRelayFilter extends OncePerRequestFilter {

    private final OAuth2AuthorizedClientService authorizedClientService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String bearerToken = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth instanceof OAuth2AuthenticationToken oauthToken) {
            String registrationId = oauthToken.getAuthorizedClientRegistrationId();
            String username = oauthToken.getName();
            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(registrationId, username);
            if (client != null && client.getAccessToken() != null) {
                bearerToken = "Bearer " + client.getAccessToken().getTokenValue();
            }
        }

        if (StringUtils.hasText(bearerToken)) {
            HeaderWrapRequest wrapReq = new HeaderWrapRequest(request);
            wrapReq.setHeader("Authorization", bearerToken);
            filterChain.doFilter(wrapReq, response);
        } else {
            filterChain.doFilter(request, response);
        }
    }

    static class HeaderWrapRequest extends HttpServletRequestWrapper {
        private final Map<String, String> headerMap = new HashMap<>();

        public HeaderWrapRequest(HttpServletRequest request) {
            super(request);
        }

        public void setHeader(String name, String value) {
            headerMap.put(name, value);
        }

        @Override
        public String getHeader(String name) {
            if (headerMap.containsKey(name)) {
                return headerMap.get(name);
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (headerMap.containsKey(name)) {
                return Collections.enumeration(Collections.singletonList(headerMap.get(name)));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new HashSet<>();
            Enumeration<String> originNames = super.getHeaderNames();
            while (originNames.hasMoreElements()) {
                names.add(originNames.nextElement());
            }
            names.addAll(headerMap.keySet());
            return Collections.enumeration(names);
        }
    }
}
