package com.saqib.eventmanagement.controller;

import com.saqib.eventmanagement.dto.RegisterRequest;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.enums.UserStatus;
import com.saqib.eventmanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute RegisterRequest request, Model model) {
        try {
            userService.registerUser(request);
            model.addAttribute("success", "Registration successful. Please login.");
            return "auth/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registerRequest", request);
            return "auth/register";
        }
    }

    @GetMapping("/dashboard")
    public String redirectDashboard(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        User user = userService.findByEmail(email);

        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }

        if (user.getRole() == Role.ORGANIZER) {
            if (user.getStatus() == UserStatus.APPROVED) {
                return "redirect:/organizer/dashboard";
            } else if (user.getStatus() == UserStatus.PENDING) {
                model.addAttribute("message", "Your organizer account is pending admin approval.");
                return "auth/pending";
            } else if (user.getStatus() == UserStatus.REJECTED) {
                model.addAttribute("message", "Your organizer request was rejected by admin.");
                return "auth/rejected";
            }
        }

        return "redirect:/user/dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }
}