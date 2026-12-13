package com.finetech.finetech_springmvc.controller;

import java.util.Collections;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.finetech.finetech_springmvc.dto.RegistrationForm;
import com.finetech.finetech_springmvc.dto.UserProfileForm;

@Controller
public class UserController {

    @GetMapping({"/", "/login"})
    public String showLogin() {
        return "user/login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam(defaultValue = "CUSTOMER") String role,
                               jakarta.servlet.http.HttpSession session) {
        session.setAttribute("loggedInRole", role);
        if ("STAFF".equals(role)) {
            return "redirect:/staff/dashboard";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String showCustomerDashboard(Model model) {
        model.addAttribute("fullName", "Customer");
        model.addAttribute("lastLogin", "13 Dec 2026, 14:50");
        model.addAttribute("unreadCount", 3);
        return "user/dashboard";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "user/register";
    }

    @PostMapping("/register")
    public String registerCustomer(@ModelAttribute RegistrationForm registrationForm, Model model) {
        if (registrationForm.getPassword() != null &&
            !registrationForm.getPassword().equals(registrationForm.getConfirmPassword())) {
            model.addAttribute("errorMessage", "Password and confirmation password do not match.");
            return "user/register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model) {
        model.addAttribute("userProfileForm", new UserProfileForm());
        model.addAttribute("activityLogs", Collections.emptyList());
        model.addAttribute("unreadCount", 3);
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute UserProfileForm form) {
        return "redirect:/profile?updated";
    }
}