package com.finetech.finetech_springmvc.controller;

import java.util.Collections;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.finetech.finetech_springmvc.dto.NotificationPreferenceForm;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @GetMapping
    public String viewNotifications(Model model) {
        model.addAttribute("notifications", Collections.emptyList());
        model.addAttribute("unreadCount", 0);
        model.addAttribute("preferenceForm", new NotificationPreferenceForm());
        return "notifications/index";
    }

    @PostMapping("/preferences")
    public String updatePreferences(@ModelAttribute NotificationPreferenceForm form, Model model) {
        if (!form.isInAppEnabled()) {
            model.addAttribute("errorMessage", "In-App notifications cannot be disabled for mandatory alerts.");
            model.addAttribute("notifications", Collections.emptyList());
            model.addAttribute("unreadCount", 0);
            return "notifications/index";
        }
        return "redirect:/notifications?saved";
    }

    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable("id") Long notificationId) {
        return "redirect:/notifications";
    }
}