package com.cycads.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DemoController {

    @GetMapping("/user")
    public String user(Model model, Authentication authentication) {
        if (!(authentication instanceof OAuth2AuthenticationToken token)) {
            return "redirect:/login";
        }

        OAuth2User principal = token.getPrincipal();
        model.addAttribute("clientId", token.getAuthorizedClientRegistrationId());
        model.addAttribute("name", principal.getAttribute("name"));
        model.addAttribute("sub", principal.getAttribute("sub"));
        model.addAttribute("email", principal.getAttribute("email"));
        model.addAttribute("phone", principal.getAttribute("phone_number"));
        model.addAttribute("authorities", principal.getAuthorities());
        return "user";
    }

    @GetMapping({"/", "/index.html"})
    public String index(Model model) {
        populateUser(model);
        return "index";
    }

    @GetMapping("/test/notification")
    public String notificationTest(Model model) {
        populateUser(model);
        return "test/notification";
    }

    @GetMapping("/test/base")
    public String baseTest(Model model) {
        populateUser(model);
        return "test/base-crud";
    }

    @GetMapping("/test/job")
    public String jobTest(Model model) {
        populateUser(model);
        return "test/job";
    }

    private void populateUser(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = "访客";
        String displayName = username;
        if (authentication != null) {
            username = authentication.getName();
            displayName = username;
            if (authentication.getPrincipal() instanceof OAuth2User principal) {
                displayName = firstNonNull(
                        principal.getAttribute("name"),
                        principal.getAttribute("preferred_username"),
                        principal.getAttribute("sub"),
                        username
                );
                model.addAttribute("authorities", principal.getAuthorities());
            }
        }
        model.addAttribute("username", username);
        model.addAttribute("displayName", displayName);
    }

    private String firstNonNull(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return "";
    }
}
