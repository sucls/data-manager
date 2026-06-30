package com.cycads.crypto.web.sign;

import com.cycads.crypto.core.client.CryptoServiceClient;
import com.cycads.crypto.core.client.DataResult;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.Date;
import java.util.Objects;

import static com.cycads.crypto.web.sign.SignatureRandomFilter.SIGNATURE_RANDOM;
import static com.cycads.crypto.web.sign.SignatureRandomFilter.SIGNATURE_RANDOM_TIME;

/**
 * 登录签名Validation过滤器
 */
public class LoginSignValidationFilter extends GenericFilterBean {

    /**
     * 证书参数
     */
    private String paramCert = "cert";
    /**
     * 签名参数
     */
    private String paramSign = "sign";

    private static final AntPathMatcher ANT_PATH_MATCHER = new AntPathMatcher();
    private static final String LOGIN_PATH = "/login";
    private static final String POST_METHOD = "POST";

    private CryptoServiceClient cryptoServiceClient;

    public LoginSignValidationFilter(CryptoServiceClient cryptoServiceClient) {
        this.cryptoServiceClient = cryptoServiceClient;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        if (!ANT_PATH_MATCHER.match(LOGIN_PATH, httpRequest.getServletPath()) || !POST_METHOD.equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String loginType = request.getParameter("loginType"); // 证书
        if (!"ukey".equals(loginType)) { //
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = ((HttpServletRequest) request).getSession();

        // 随机数有效期验证
        Object timeStr = session.getAttribute(SIGNATURE_RANDOM_TIME);
        if (timeStr != null && timeStr instanceof Long time) {
            if (new Date().getTime() - time > 60 * 1000 * 10) {
                //
            }
        }

        String randomStr = Objects.toString(session.getAttribute(SIGNATURE_RANDOM), null);
        String cert = request.getParameter(paramCert); // 证书
        String sign = request.getParameter(paramSign); // 签名后的数据

        VerifyResult verifyResult = checkLoginSign(cert, sign, randomStr);
        if (!verifyResult.result) {
            session.setAttribute("loginErrorMessage", verifyResult.error);
            throw new SignValidationException(verifyResult.error);
        }
        chain.doFilter(request, response);
    }

    private VerifyResult checkLoginSign(String cert, String sign, String randomStr) {
        if (StringUtils.isEmpty(cert)) {
            return VerifyResult.error("证书不能为空");
        }
        if (StringUtils.isEmpty(sign)) {
            return VerifyResult.error("签名不能为空");
        }
        if (StringUtils.isEmpty(randomStr)) {
            return VerifyResult.error("签名原文不能为空");
        }
        DataResult.SignResult signResult = cryptoServiceClient.loginVerifySign(cert, randomStr, sign);
        if (signResult.isSuccess() && signResult.verified()) {
            return VerifyResult.ok();
        }
        return VerifyResult.error("用户签名校验失败");
    }

    private static class VerifyResult {
        boolean result;
        String error;

        public VerifyResult(boolean result, String error) {
            this.result = result;
            this.error = error;
        }

        public static VerifyResult ok() {
            return new VerifyResult(true, null);
        }

        public static VerifyResult error(String error) {
            return new VerifyResult(false, error);
        }
    }
}
