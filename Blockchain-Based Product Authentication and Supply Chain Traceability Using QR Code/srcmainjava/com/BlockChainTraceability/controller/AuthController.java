package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // ================= LOGIN PAGE =================
    @GetMapping("/login")
    public String login() {
        return "login"; // Thymeleaf template login.html
    }

    // ================= REGISTER PAGE =================
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // Thymeleaf template register.html
    }

    // ================= REGISTER ACTION =================
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {

        try {
            // Ensure role prefix for Spring Security
            if (!user.getRole().startsWith("ROLE_")) {
                user.setRole("ROLE_" + user.getRole().toUpperCase());
            }

            // Register user via service
            userService.registerUser(user);

            // Redirect to login with success message
            return "redirect:/login?success";

        } catch (Exception e) {
            // Return to registration page with error message
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
