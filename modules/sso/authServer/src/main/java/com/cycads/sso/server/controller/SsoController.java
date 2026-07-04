package com.cycads.sso.server.controller;

import com.cycads.crypto.helper.api.CryptoService;
import com.cycads.sso.server.config.AppConfig;
import com.cycads.sso.server.config.SsoProperties;
import com.cycads.sso.server.util.WebRequestUtils;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.cycads.sso.server.constants.OAuthConstants.SESSION_CLIENT_APP_NAME;

@Controller
public class SsoController {

    @Resource
    private LoginPageFinder loginPageFinder;

    private final CryptoService cryptoService;
    private final SsoProperties properties;
    private final RegisteredClientRepository registeredClientRepository;
    private final OAuth2AuthorizationConsentService authorizationConsentService;

    private static final Map<String, String> SCOPE_DESCRIPTIONS = Map.of(
            "openid", "获取您的唯一标识",
            "profile", "获取您的基本资料",
            "email", "获取您的邮箱地址",
            "phone", "获取您的手机号",
            "api.read", "读取您的数据",
            "api.write", "修改您的数据"
    );

    public SsoController(CryptoService cryptoService,
                         SsoProperties properties,
                         RegisteredClientRepository registeredClientRepository,
                         OAuth2AuthorizationConsentService authorizationConsentService) {
        this.cryptoService = cryptoService;
        this.properties = properties;
        this.registeredClientRepository = registeredClientRepository;
        this.authorizationConsentService = authorizationConsentService;
    }

    @GetMapping({"/login"})
    public String login(HttpServletRequest request, Model model) {
        String loginPage = "login";

        var token = SecurityContextHolder.getContext().getAuthentication();
        if (token != null && token.isAuthenticated() && !(token instanceof AnonymousAuthenticationToken)) {
            request.getSession().invalidate();
        }
        AppConfig appConfig = loginPageFinder.findLoginApp(WebRequestUtils.getClientId(request)); // clientId
        if (appConfig != null) {
            if (appConfig.getAppTitle() != null) {
                model.addAttribute("appTitle", appConfig.getAppTitle());
            }
            if (appConfig.getLoginPage() != null) {
                loginPage = appConfig.getLoginPage();
            }
        }

        // 前端密码加密开关与公钥
        Boolean encryptPassword = properties.getEncryptPassword();
        model.addAttribute("encryptPassword", encryptPassword != null && encryptPassword);
        if (Boolean.TRUE.equals(encryptPassword)) {
            String publicKey = cryptoService.getKeyPair().getPublicKey();
            model.addAttribute("publicKey", wrapPublicKeyToPem(publicKey));
        }

        return loginPage;
    }

    @GetMapping("/principal")
    public Principal getUserPrincipal(Principal principal) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println( authentication.getPrincipal() );
        return principal;
    }

    @GetMapping("/oauth2/consent")
    public String consent(@RequestParam(value = OAuth2ParameterNames.SCOPE) String scope,
                          @RequestParam(name = OAuth2ParameterNames.CLIENT_ID) String clientId,
                          @RequestParam(name = OAuth2ParameterNames.STATE) String state,
                          @RequestParam(name = OAuth2ParameterNames.USER_CODE, required = false) String userCode,
                          Authentication authentication, Model model) {
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
        if (registeredClient == null) {
            throw new RuntimeException("客户端不存在");
        }

        Set<String> authorizedScopes = Optional.ofNullable(
                        authorizationConsentService.findById(registeredClient.getId(), authentication.getName()))
                .map(OAuth2AuthorizationConsent::getScopes)
                .orElse(Collections.emptySet());

        Set<String> scopesToApprove = new LinkedHashSet<>();
        Set<String> previouslyApprovedScopes = new LinkedHashSet<>();
        for (String requestedScope : org.springframework.util.StringUtils.delimitedListToStringArray(scope, " ")) {
            if (authorizedScopes.contains(requestedScope)) {
                previouslyApprovedScopes.add(requestedScope);
            } else {
                scopesToApprove.add(requestedScope);
            }
        }

        model.addAttribute("clientId", clientId);
        model.addAttribute("state", state);
        model.addAttribute("userCode", userCode);
        model.addAttribute("principalName", authentication.getName());
        model.addAttribute("scopes", withDescription(scopesToApprove));
        model.addAttribute("previouslyApprovedScopes", withDescription(previouslyApprovedScopes));
        return "consent";
    }

    /**
     *
     * @param request
     * @return
     */
    @GetMapping(value = {"/", "/index.html"})
    public String index(HttpServletRequest request, Model model) {
        // 多客户端时，识别当前客户端
        // 1. 从请求参数取
        // 2. 从session _LOGIN_APP_NAME_ 参数取
        // 3. 从auth2设置的请求参数取
        String clientId = findClientIdByRequest(request);
        AppConfig appConfig = clientId != null ? properties.getClientApp(clientId) : null;

        String successUrl = appConfig != null ? appConfig.getSuccessUrl(properties.getSuccessUrl()) : properties.getSuccessUrl();

        if (StringUtils.isEmpty(successUrl)) {
            AppConfig defaultConfig = loginPageFinder.findLoginApp(clientId);
            if (defaultConfig != null && defaultConfig.getAppTitle() != null) {
                model.addAttribute("appTitle", defaultConfig.getAppTitle());
            }
            return "index";
        }
        return "redirect:" + successUrl;
    }

    private String findClientIdByRequest(HttpServletRequest request) {
        String clientId = request.getParameter("appName");
        if (StringUtils.isNotEmpty(clientId)) {
            return clientId;
        }
        Object appName = request.getSession().getAttribute(SESSION_CLIENT_APP_NAME);
        if (appName != null && StringUtils.isNotEmpty(appName.toString())) {
            return appName.toString();
        }
        return WebRequestUtils.getClientId(request);
    }

    /**
     * 将 Base64 DER 公钥包装为 PEM 格式，供 jsencrypt 使用。
     */
    private static String wrapPublicKeyToPem(String base64PublicKey) {
        if (base64PublicKey == null || base64PublicKey.isBlank()) {
            return "";
        }
        String key = base64PublicKey.replaceAll("\\s+", "");
        StringBuilder pem = new StringBuilder("-----BEGIN PUBLIC KEY-----\n");
        for (int i = 0; i < key.length(); i += 64) {
            pem.append(key, i, Math.min(i + 64, key.length())).append("\n");
        }
        pem.append("-----END PUBLIC KEY-----");
        return pem.toString();
    }

    private static Set<ScopeWithDescription> withDescription(Set<String> scopes) {
        Set<ScopeWithDescription> result = new LinkedHashSet<>();
        for (String s : scopes) {
            result.add(new ScopeWithDescription(s, SCOPE_DESCRIPTIONS.getOrDefault(s, "未说明的权限")));
        }
        return result;
    }

    public static class ScopeWithDescription {
        public final String scope;
        public final String description;

        public ScopeWithDescription(String scope, String description) {
            this.scope = scope;
            this.description = description;
        }
    }

}
