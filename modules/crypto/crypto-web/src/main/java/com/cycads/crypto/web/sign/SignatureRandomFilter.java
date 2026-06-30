package com.cycads.crypto.web.sign;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 签名Random过滤器
 */
public class SignatureRandomFilter extends GenericFilterBean {

    public static final String SIGNATURE_RANDOM = "SIGNATURE_RANDOM";
    public static final String SIGNATURE_RANDOM_TIME = "SIGNATURE_RANDOM_TIME";

    private static final AntPathMatcher ANT_PATH_MATCHER = new AntPathMatcher();
    private static final String LOGIN_PATH = "/login";
    private static final String GET_METHOD = "GET";

    private Supplier<String> randomGenerator = () -> Base64.getEncoder().encodeToString(UUID.randomUUID().toString().getBytes());

    public void setRandomGenerator(Supplier<String> randomGenerator) {
        this.randomGenerator = randomGenerator;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        if (ANT_PATH_MATCHER.match(LOGIN_PATH, httpRequest.getServletPath()) && GET_METHOD.equalsIgnoreCase(httpRequest.getMethod())) {
            HttpSession session = ((HttpServletRequest) request).getSession();
            session.setAttribute(SIGNATURE_RANDOM, randomGenerator.get());
            session.setAttribute(SIGNATURE_RANDOM_TIME, new Date().getTime());
        }
        chain.doFilter(request, response);
    }

}
