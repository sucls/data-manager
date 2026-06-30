package com.cycads.sso.server.authentication;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import java.io.IOException;

/**
 * GenericAuthentication失败处理器
 */
public class GenericAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    public GenericAuthenticationFailureHandler() {
    }

    public GenericAuthenticationFailureHandler(String defaultFailureUrl) {
        super(defaultFailureUrl);
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String message = "登录失败！";
        if (exception instanceof UsernameNotFoundException) {
            message = "用户不存在！";
        } else if (exception instanceof BadCredentialsException) {
            message = "用户名或密码错误！";
        }
        request.getSession().setAttribute("loginErrorMessage", message); // 失败重定向没法放到请求中
        super.onAuthenticationFailure(request, response, exception);
    }

}
