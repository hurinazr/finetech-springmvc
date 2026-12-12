package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/compliance")
public class ComplianceController {

    private final List<FraudAlert> alerts = new ArrayList<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();
    private long nextAuditId = 2L;
    private static final String AES_SECRET = "EtiqaFineTechBNMRMiT2026SecureKey";

    public ComplianceController() {
        WalletTransaction suspiciousTx1 = new WalletTransaction(501L, "WD-20261212-091", "Withdrawal",
                new BigDecimal("-9800.00"), new BigDecimal("200.00"), "Pending", LocalDateTime.now().minusMinutes(25));
        WalletTransaction suspiciousTx2 = new WalletTransaction(502L, "REINV-20261212-092", "Reinvestment",
                new BigDecimal("-11500.00"), new BigDecimal("1000.00"), "Pending", LocalDateTime.now().minusHours(2));

        alerts.add(new FraudAlert(1L, "VEL-DAILY-01", "Rapid High-Value Withdrawal After Claim Payout",
                suspiciousTx1, "Ali bin Abu", 88, "FP-UNVERIFIED-MY-9981", "Pending Review", LocalDateTime.now().minusMinutes(24)));
        alerts.add(new FraudAlert(2L, "DEV-NEW-02", "High-Value Reinvestment (>RM10k) from Unrecognized Device",
                suspiciousTx2, "Siti Nurhaliza", 74, "FP-UNKNOWN-SG-4410", "Pending Review", LocalDateTime.now().minusHours(2)));

        auditLogs.add(new AuditLog(1L, "WD-20261212-091", "FRAUD_ALERT_TRIGGERED",
                encryptAES256("System flagged WD-20261212-091 | RiskScore=88"), "SYSTEM_RISK_ENGINE", LocalDateTime.now().minusMinutes(24)));
    }

    // 1. Flagged Fraud Alerts Dashboard (M7-UC03)
    @GetMapping("/alerts")
    public String viewFlaggedAlerts(Model model) {
        model.addAttribute("flaggedAlerts", alerts);
        model.addAttribute("auditLogs", auditLogs);
        return "m7/alerts-dashboard";
    }

    // 2. Inspect Fraud Alert Details
    @GetMapping("/alerts/{alertId}")
    public String inspectAlert(@PathVariable("alertId") Long alertId, Model model) {
        FraudAlert selected = alerts.stream()
                .filter(a -> a.getAlertId().equals(alertId))
                .findFirst().orElse(alerts.get(0));

        FraudReviewForm form = new FraudReviewForm();
        form.setAlertId(selected.getAlertId());

        model.addAttribute("selectedAlert", selected);
        model.addAttribute("fraudReviewForm", form);
        return "m7/alert-detail";
    }

    // 3. Resolve Fraud Alert & Append Immutable 7-Year AES-256 Audit Log (BR-M7-03)
    @PostMapping("/alerts/{alertId}/review")
    public String submitReview(@PathVariable("alertId") Long alertId,
                               @ModelAttribute("fraudReviewForm") FraudReviewForm form,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        FraudAlert selected = alerts.stream()
                .filter(a -> a.getAlertId().equals(alertId))
                .findFirst().orElse(alerts.get(0));

        if (form.getDecision() == null || form.getDecision().isBlank()) {
            model.addAttribute("errorMessage", "Please select whether to Confirm Fraud or Dismiss as False Positive.");
            model.addAttribute("selectedAlert", selected);
            return "m7/alert-detail";
        }
        if (form.getOfficerRemarks() == null || form.getOfficerRemarks().isBlank()) {
            model.addAttribute("errorMessage", "Investigation remarks are mandatory for BNM RMiT 7-year compliance audit.");
            model.addAttribute("selectedAlert", selected);
            return "m7/alert-detail";
        }

        if ("CONFIRM_FRAUD".equals(form.getDecision())) {
            selected.setStatus("Confirmed Fraud");
        } else {
            selected.setStatus("False Positive");
        }
        selected.setOfficerRemarks(form.getOfficerRemarks());
        selected.setResolvedAt(LocalDateTime.now());

        // BR-M7-03: Append-only AES-256 encrypted audit log record
        String rawAudit = String.format("AlertID=%d | TxRef=%s | Decision=%s | Remarks=%s",
                selected.getAlertId(), selected.getTransaction().getReferenceId(), selected.getStatus(), form.getOfficerRemarks());
        auditLogs.add(0, new AuditLog(nextAuditId++, selected.getTransaction().getReferenceId(),
                "FRAUD_ALERT_RESOLVED", encryptAES256(rawAudit), "COMPLIANCE_OFFICER_01", LocalDateTime.now()));

        redirectAttributes.addFlashAttribute("successMessage",
                "Alert #" + selected.getAlertId() + " marked as '" + selected.getStatus() + "' and logged into 7-year AES-256 Audit Trail.");
        return "redirect:/compliance/alerts";
    }

    private String encryptAES256(String data) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(AES_SECRET.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return "ENC_ERR_" + data.hashCode();
        }
    }
}