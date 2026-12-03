package com.biddutpao.web.controller;

import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(@RequestParam(value = "role", required = false) String role, Model model) {
        model.addAttribute("selectedRole", normalizeRole(role));
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "PROSUMER";
        }
        String value = role.trim().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "PROSUMER", "CONSUMER", "ADMIN" -> value;
            default -> "PROSUMER";
        };
    }
}
