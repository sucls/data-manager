package com.cycads.sso.server.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CustomErrorController implements ErrorController {
    @Value("${sso.success-url:/}")
    private String homeUrl = "/";

    @GetMapping("/error")
    public String handleError(@RequestParam(name = "continue", required = false) String continueUrl) {
        return "redirect:" + homeUrl;
    }
}