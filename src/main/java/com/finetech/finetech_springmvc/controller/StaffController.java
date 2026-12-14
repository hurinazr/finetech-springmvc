package com.finetech.finetech_springmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/staff")
public class StaffController {

    // Redirects /staff/dashboard to the unified /dashboard route
    @GetMapping("/dashboard")
    public String showStaffDashboard() {
        return "redirect:/dashboard";
    }

    // Module 1: Approve Customer KYC Verification
    @PostMapping("/customers/{id}/verify-kyc")
    public String verifyCustomerKyc(@PathVariable Long id) {
        return "redirect:/dashboard?kycApproved";
    }

    // Module 1: Toggle Customer Account Status (ACTIVE / DEACTIVATED)
    @PostMapping("/customers/{id}/toggle-status")
    public String toggleCustomerStatus(@PathVariable Long id) {
        return "redirect:/dashboard?statusUpdated";
    }

    // Module 8: Broadcast System Notification to Active Customers
    @PostMapping("/notifications/broadcast")
    public String sendBroadcast(@RequestParam String title,
                                @RequestParam String channel,
                                @RequestParam String message) {
        return "redirect:/dashboard?broadcastSent";
    }
}