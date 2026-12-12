package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.PayoutForm;
import com.finetech.finetech_springmvc.dto.PayoutRecord;
import com.finetech.finetech_springmvc.service.PayoutReconciliationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/m2/payouts")
public class PayoutController {

    private final PayoutReconciliationService service;

    public PayoutController(PayoutReconciliationService service) {
        this.service = service;
    }

    @GetMapping
    public String listPayouts(Model model) {
        model.addAttribute("payouts", service.getAllPayouts());
        return "m2/payout-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("payoutForm")) {
            model.addAttribute("payoutForm", new PayoutForm());
        }
        return "m2/payout-form";
    }

    @PostMapping
    public String createPayout(@ModelAttribute("payoutForm") PayoutForm form,
                               @RequestParam(defaultValue = "claim_officer_1") String actor,
                               RedirectAttributes ra,
                               Model model) {
        try {
            PayoutRecord created = service.createPayout(form, actor);
            ra.addFlashAttribute("successMessage", "Payout #" + created.getPayoutId() + " created in PENDING_APPROVAL.");
            return "redirect:/m2/payouts/" + created.getPayoutId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "m2/payout-form";
        }
    }

    @GetMapping("/{id}")
    public String viewPayout(@PathVariable Long id, Model model) {
        model.addAttribute("payout", service.getPayout(id));
        return "m2/payout-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelPayout(@PathVariable Long id,
                               @RequestParam(defaultValue = "claim_officer_1") String actor,
                               @RequestParam String reason,
                               RedirectAttributes ra) {
        try {
            service.cancelPayout(id, actor, reason);
            ra.addFlashAttribute("successMessage", "Payout #" + id + " marked as CANCELLED.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/m2/payouts/" + id;
    }

    @PostMapping("/{id}/review")
    public String reviewByFinance(@PathVariable Long id,
                                  @RequestParam(defaultValue = "finance_officer_1") String actor,
                                  @RequestParam String decision,
                                  @RequestParam(required = false) String reason,
                                  RedirectAttributes ra) {
        try {
            PayoutRecord updated = service.reviewByFinance(id, actor, "APPROVE".equalsIgnoreCase(decision), reason);
            ra.addFlashAttribute("successMessage", "Payout #" + id + " status: " + updated.getStatus());
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/m2/payouts/" + id;
    }
}