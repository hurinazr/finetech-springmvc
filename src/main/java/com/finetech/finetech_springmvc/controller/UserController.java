package com.finetech.finetech_springmvc.controller;

import java.util.Collections;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.finetech.finetech_springmvc.dto.RegistrationForm;
import com.finetech.finetech_springmvc.dto.UserProfileForm;

@Controller
public class UserController {

    @GetMapping({"/", "/login"})
    public String showLogin() {
        return "user/login";
    }

    @PostMapping("/login")
    public String processLogin() {
        return "redirect:/profile";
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
        model.addAttribute("unreadCount", 1);
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute UserProfileForm form) {
        return "redirect:/profile?updated";
    }
}