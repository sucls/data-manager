package com.cycads.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @Value("${spring.application.name}")
    private String registrationId;

    private static final String AUTHORIZATION_URL = "redirect:/oauth2/authorization/";

    @GetMapping("/login")
    public String login() {
        return AUTHORIZATION_URL + registrationId;
    }

    @GetMapping("/logout")
    public String logout() {
        return AUTHORIZATION_URL + registrationId;
    }
}
