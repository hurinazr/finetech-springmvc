package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/takaful")
public class ReinvestmentController {

    private final Wallet demoWallet = new Wallet(1L, 1001L, new BigDecimal("12500.00"), new BigDecimal("0.00"));
    private final List<TakafulProduct> products = new ArrayList<>();
    private final List<TakafulPolicy> policies = new ArrayList<>();
    private final List<WalletTransaction> txLedger = new ArrayList<>();
    private long nextPolicyId = 2L;

    public ReinvestmentController() {
        products.add(new TakafulProduct(1L, "ETQ-FAM-01", "Etiqa Family Takaful Shield", "Family & Medical", new BigDecimal("250.00"), 12, true));
        products.add(new TakafulProduct(2L, "ETQ-SAV-02", "Etiqa Barakah Education & Savings", "Investment-Linked", new BigDecimal("500.00"), 36, true));
        products.add(new TakafulProduct(3L, "ETQ-MOT-03", "Etiqa Comprehensive Motor Takaful", "General Takaful", new BigDecimal("350.00"), 12, true));

        policies.add(new TakafulPolicy(1L, "POL-20261115-001", "Ali bin Abu", products.get(0), "REINV-20261115-001",
                new BigDecimal("600.00"), "SITI BINTI AHMAD", "920415-10-5432", "Active", LocalDate.now().plusMonths(11), LocalDateTime.now().minusMonths(1)));
    }

    // 1. Browse Eligible Takaful Plans (M4-UC01)
    @GetMapping({"", "/products"})
    public String showCatalog(Model model) {
        model.addAttribute("availableProducts", products);
        model.addAttribute("policies", policies);
        model.addAttribute("wallet", demoWallet);
        return "m4/catalog";
    }

    // 2. Show Purchase Takaful Form (M4-UC02)
    @GetMapping("/purchase/{productId}")
    public String showPurchaseForm(@PathVariable("productId") Long productId, Model model) {
        TakafulProduct selected = products.stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst().orElse(products.get(0));

        ReinvestmentForm form = new ReinvestmentForm();
        form.setProductId(selected.getProductId());
        form.setContributionAmount(selected.getMinPremium());

        model.addAttribute("selectedProduct", selected);
        model.addAttribute("wallet", demoWallet);
        model.addAttribute("reinvestmentForm", form);
        return "m4/purchase-form";
    }

    // 3. Process Takaful Purchase Submission (BR-M4-01 & BR-M4-03)
    @PostMapping("/purchase")
    public String submitPurchase(@ModelAttribute("reinvestmentForm") ReinvestmentForm form, Model model) {
        TakafulProduct selected = products.stream()
                .filter(p -> p.getProductId().equals(form.getProductId()))
                .findFirst().orElse(products.get(0));

        if (form.getContributionAmount() == null || form.getContributionAmount().compareTo(selected.getMinPremium()) < 0) {
            model.addAttribute("errorMessage", "Minimum contribution for " + selected.getProductName() + " is RM " + selected.getMinPremium() + ".");
            model.addAttribute("selectedProduct", selected);
            model.addAttribute("wallet", demoWallet);
            return "m4/purchase-form";
        }
        // BR-M4-01: Check available eMoney balance
        if (form.getContributionAmount().compareTo(demoWallet.getAvailableBalance()) > 0) {
            model.addAttribute("errorMessage", "Insufficient eMoney wallet balance (Available: RM " + demoWallet.getAvailableBalance() + ").");
            model.addAttribute("selectedProduct", selected);
            model.addAttribute("wallet", demoWallet);
            return "m4/purchase-form";
        }
        if (form.getBeneficiaryName() == null || form.getBeneficiaryName().isBlank()
                || form.getBeneficiaryNric() == null || form.getBeneficiaryNric().isBlank()) {
            model.addAttribute("errorMessage", "Please enter both beneficiary full name and NRIC number.");
            model.addAttribute("selectedProduct", selected);
            model.addAttribute("wallet", demoWallet);
            return "m4/purchase-form";
        }
        if (!form.isDeclarationAccepted()) {
            model.addAttribute("errorMessage", "You must accept the Takaful Shariah contract declaration.");
            model.addAttribute("selectedProduct", selected);
            model.addAttribute("wallet", demoWallet);
            return "m4/purchase-form";
        }

        // Deduct available eMoney balance & record shared WalletTransaction (M5)
        demoWallet.setAvailableBalance(demoWallet.getAvailableBalance().subtract(form.getContributionAmount()));
        long id = nextPolicyId++;
        String txRef = "REINV-20261212-00" + id;
        String certNo = "POL-20261212-00" + id;

        txLedger.add(0, new WalletTransaction(id, txRef, "Reinvestment", form.getContributionAmount().negate(),
                demoWallet.getAvailableBalance(), "Completed", LocalDateTime.now()));

        // BR-M4-03: > RM 10,000 requires manual Finance Officer approval
        String status = form.getContributionAmount().compareTo(new BigDecimal("10000.00")) > 0
                ? "Pending Approval"
                : "Active";

        TakafulPolicy newPolicy = new TakafulPolicy(id, certNo, "Ali bin Abu", selected, txRef,
                form.getContributionAmount(), form.getBeneficiaryName().toUpperCase(), form.getBeneficiaryNric(),
                status, LocalDate.now().plusMonths(selected.getTenureMonths()), LocalDateTime.now());
        policies.add(0, newPolicy);

        return "redirect:/takaful/receipt/" + id;
    }

    // 4. Show Policy Confirmation Receipt
    @GetMapping("/receipt/{policyId}")
    public String showReceipt(@PathVariable("policyId") Long policyId, Model model) {
        TakafulPolicy receipt = policies.stream()
                .filter(p -> p.getPolicyId().equals(policyId))
                .findFirst().orElse(policies.get(0));
        model.addAttribute("policyReceipt", receipt);
        model.addAttribute("wallet", demoWallet);
        return "m4/receipt";
    }
}