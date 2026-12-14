package com.finetech.finetech_springmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/staff")
public class StaffController {

    @GetMapping("/dashboard")
    public String showStaffDashboard() {
        return "redirect:/dashboard";
    }

    @PostMapping("/customers/{id}/verify-kyc")
    public String verifyCustomerKyc(@PathVariable Long id) {
        return "redirect:/dashboard?kycApproved";
    }

    @PostMapping("/customers/{id}/review-deactivation")
    public String reviewDeactivation(@PathVariable Long id,
                                     @RequestParam boolean approve,
                                     HttpSession session) {
        if (approve) {
            session.setAttribute("demoAccountStatus", "DEACTIVATED");
        } else {
            session.setAttribute("demoAccountStatus", "ACTIVE");
            session.removeAttribute("demoDeactivationReason");
        }
        return "redirect:/dashboard?statusUpdated";
    }

    @PostMapping("/customers/{id}/toggle-status")
    public String toggleCustomerStatus(@PathVariable Long id, HttpSession session) {
        String current = (String) session.getAttribute("demoAccountStatus");
        session.setAttribute("demoAccountStatus", "DEACTIVATED".equals(current) ? "ACTIVE" : "DEACTIVATED");
        return "redirect:/dashboard?statusUpdated";
    }

    @PostMapping("/notifications/broadcast")
    public String sendBroadcast(@RequestParam String title,
                                @RequestParam String channel,
                                @RequestParam String message) {
        return "redirect:/dashboard?broadcastSent";
    }
}