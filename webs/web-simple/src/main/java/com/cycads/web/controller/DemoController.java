package com.cycads.web.controller;

import org.springframework.security.core.Authentication;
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
    public String index() {
        return "index";
    }
}
