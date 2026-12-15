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

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    @GetMapping({"/", "/login"})
    public String showLogin(HttpSession session) {
        session.removeAttribute("loggedInRole");
        return "user/login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam(defaultValue = "CUSTOMER") String role,
                               HttpSession session) {
        session.setAttribute("loggedInRole", role);
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model, HttpSession session) {
        String role = (String) session.getAttribute("loggedInRole");

        if ("STAFF".equals(role)) {
            model.addAttribute("customers", Collections.emptyList());
            model.addAttribute("totalUsers", 0);
            model.addAttribute("pendingKycCount", 0);
            model.addAttribute("deactivatedCount", 0);
            model.addAttribute("notificationsSentToday", 0);
        } else {
            model.addAttribute("fullName", "Customer");
            model.addAttribute("latestNotifications", Collections.emptyList());
            model.addAttribute("unreadCount", 0);
        }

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
        model.addAttribute("unreadCount", 0);
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute UserProfileForm form) {
        return "redirect:/profile?updated";
    }

    @PostMapping("/profile/deactivate")
    public String requestDeactivation(@RequestParam String reason, HttpSession session) {
        session.setAttribute("demoAccountStatus", "DEACTIVATION_PENDING");
        session.setAttribute("demoDeactivationReason", reason);
        return "redirect:/profile?deactivationRequested";
    }
}