package com.hoanganh.baitap10.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class JwtPortalController {

    @GetMapping("/jwt")
    public String jwtRoot() {
        return "redirect:/jwt-login";
    }

    @GetMapping("/jwt-login")
    public String jwtLoginPage() {
        return "jwt-login";
    }

    @GetMapping("/user/profile")
    public String jwtProfilePage() {
        return "jwt-profile";
    }
}
