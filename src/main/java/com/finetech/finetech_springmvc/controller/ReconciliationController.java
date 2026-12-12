package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.ReconciliationBatchDto;
import com.finetech.finetech_springmvc.dto.ReconciliationForm;
import com.finetech.finetech_springmvc.service.PayoutReconciliationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/m6")
public class ReconciliationController {

    private final PayoutReconciliationService service;

    public ReconciliationController(PayoutReconciliationService service) {
        this.service = service;
    }

    @GetMapping("/daily")
    public String dailyReview(@RequestParam(required = false)
                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              Model model) {
        LocalDate target = date != null ? date : LocalDate.now();
        model.addAttribute("selectedDate", target);
        model.addAttribute("dailyPayouts", service.getPayoutsByDate(target));
        model.addAttribute("auditLogs", service.getAuditLogs());
        return "m6/daily-review";
    }

    @PostMapping("/payouts/{id}/flag")
    public String flagSuspicious(@PathVariable Long id,
                                 @RequestParam(defaultValue = "finance_officer_1") String actor,
                                 @RequestParam String remark,
                                 RedirectAttributes ra) {
        try {
            service.flagSuspicious(id, actor, remark);
            ra.addFlashAttribute("successMessage", "Payout #" + id + " flagged as FLAGGED_SUSPICIOUS.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/m6/daily";
    }

    @PostMapping("/payouts/{id}/manager-decision")
    public String managerDecision(@PathVariable Long id,
                                  @RequestParam(defaultValue = "manager_1") String actor,
                                  @RequestParam String decision,
                                  @RequestParam(required = false) String justification,
                                  RedirectAttributes ra) {
        try {
            service.decideHighValue(id, actor, "APPROVE".equalsIgnoreCase(decision), justification);
            ra.addFlashAttribute("successMessage", "Manager decision recorded for Payout #" + id + ".");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/m6/daily";
    }

    @GetMapping("/reconciliations/new")
    public String showReconcileForm(Model model) {
        if (!model.containsAttribute("reconciliationForm")) {
            ReconciliationForm form = new ReconciliationForm();
            form.setSettlementDate(LocalDate.now());
            model.addAttribute("reconciliationForm", form);
        }
        model.addAttribute("batches", service.getBatches());
        return "m6/reconciliation-form";
    }

    @PostMapping("/reconciliations")
    public String runReconciliation(@ModelAttribute("reconciliationForm") ReconciliationForm form,
                                    @RequestParam(defaultValue = "finance_officer_1") String actor,
                                    RedirectAttributes ra,
                                    Model model) {
        try {
            ReconciliationBatchDto batch = service.reconcile(
                    form.getSettlementDate(), form.getReportedWalletTotal(), actor);
            if (batch.getVarianceAmount().signum() != 0) {
                ra.addFlashAttribute("errorMessage",
                        "Zero-variance check failed: discrepancy of RM " + batch.getVarianceAmount()
                                + " detected; batch cannot be certified as RECONCILED");
            } else {
                ra.addFlashAttribute("successMessage", "Batch #" + batch.getBatchId() + " certified as RECONCILED.");
            }
            return "redirect:/m6/reconciliations/" + batch.getBatchId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("batches", service.getBatches());
            return "m6/reconciliation-form";
        }
    }

    @GetMapping("/reconciliations/{id}")
    public String viewReconciliation(@PathVariable Long id, Model model) {
        model.addAttribute("batch", service.getBatch(id));
        return "m6/reconciliation-result";
    }
}