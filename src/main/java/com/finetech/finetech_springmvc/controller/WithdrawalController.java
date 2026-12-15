package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.BankAccount;
import com.finetech.finetech_springmvc.dto.Wallet;
import com.finetech.finetech_springmvc.dto.WithdrawalForm;
import com.finetech.finetech_springmvc.dto.WithdrawalRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/withdrawals")
public class WithdrawalController {

    // In-memory demo state for Phase 1 Front-End Demo
    private final Wallet demoWallet = new Wallet(1L, 1001L, new BigDecimal("8500.00"), new BigDecimal("6000.00"));
    private final List<BankAccount> linkedAccounts = new ArrayList<>();
    private final List<WithdrawalRequest> requests = new ArrayList<>();
    private long nextId = 3L;

    public WithdrawalController() {
        linkedAccounts.add(new BankAccount(1L, "Maybank", "MBBEMYKL", "**** 4821", "ALI BIN ABU", "Verified"));
        linkedAccounts.add(new BankAccount(2L, "CIMB Bank", "CIBBMYKL", "**** 9034", "ALI BIN ABU", "Verified"));

        requests.add(new WithdrawalRequest(1L, "WD-20261201-001", "Ali bin Abu", "Maybank (**** 4821)", new BigDecimal("6000.00"), "Pending Review", LocalDateTime.now().minusHours(3)));
        requests.add(new WithdrawalRequest(2L, "WD-20261128-002", "Ali bin Abu", "CIMB Bank (**** 9034)", new BigDecimal("1200.00"), "Completed", LocalDateTime.now().minusDays(4)));
    }

    // 1. Showing the Request Withdrawal Form (SCRUM-19)
    @GetMapping("/new")
    public String showWithdrawalForm(Model model) {
        model.addAttribute("withdrawalForm", new WithdrawalForm());
        model.addAttribute("wallet", demoWallet);
        model.addAttribute("linkedAccounts", linkedAccounts);
        return "withdrawals/withdrawal-form";
    }

    // 2. The Processing of the Withdrawal Submission 
    @PostMapping
    public String submitWithdrawal(@ModelAttribute("withdrawalForm") WithdrawalForm form, Model model) {
        if (form.getBankAccountId() == null) {
            model.addAttribute("errorMessage", "Please select a verified Malaysian bank account.");
            model.addAttribute("wallet", demoWallet);
            model.addAttribute("linkedAccounts", linkedAccounts);
            return "withdrawals/withdrawal-form";
        }
        if (form.getAmount() == null || form.getAmount().compareTo(new BigDecimal("50.00")) < 0
                || form.getAmount().compareTo(demoWallet.getAvailableBalance()) > 0) {
            model.addAttribute("errorMessage", "Amount must be between RM 50.00 and your available balance (RM " + demoWallet.getAvailableBalance() + ").");
            model.addAttribute("wallet", demoWallet);
            model.addAttribute("linkedAccounts", linkedAccounts);
            return "withdrawals/withdrawal-form";
        }
        if (form.getOtpCode() == null || !form.getOtpCode().matches("\\d{6}")) {
            model.addAttribute("errorMessage", "Please enter a valid 6-digit OTP sent to your mobile phone.");
            model.addAttribute("wallet", demoWallet);
            model.addAttribute("linkedAccounts", linkedAccounts);
            return "withdrawals/withdrawal-form";
        }

        // Applying the M3-BR03: Immediately hold funds
        demoWallet.setAvailableBalance(demoWallet.getAvailableBalance().subtract(form.getAmount()));
        demoWallet.setHeldBalance(demoWallet.getHeldBalance().add(form.getAmount()));

        // Applying the M3-BR02: <= RM 5,000 auto-approved; > RM 5,000 Pending Review
        String status;
        if (form.getAmount().compareTo(new BigDecimal("5000.00")) <= 0) {
            status = "Approved";
        } else {
            status = "Pending Review";
        }

        BankAccount selected = linkedAccounts.stream()
                .filter(a -> a.getBankAccountId().equals(form.getBankAccountId()))
                .findFirst().orElse(linkedAccounts.get(0));

        long id = nextId++;
        String ref = "WD-20261207-00" + id;
        requests.add(0, new WithdrawalRequest(id, ref, "Ali bin Abu",
                selected.getBankName() + " (" + selected.getMaskedAccountNo() + ")",
                form.getAmount(), status, LocalDateTime.now()));

        return "redirect:/withdrawals/" + id;
    }

    // 3. Showing the Withdrawal Receipt (SCRUM-19 / SCRUM-20)
    @GetMapping("/{id}")
    public String showWithdrawalReceipt(@PathVariable("id") Long id, Model model) {
        WithdrawalRequest receipt = requests.stream()
                .filter(r -> r.getWithdrawalId().equals(id))
                .findFirst().orElse(requests.get(0));
        model.addAttribute("withdrawalReceipt", receipt);
        model.addAttribute("wallet", demoWallet);
        return "withdrawals/withdrawal-receipt";
    }

    // 4. Showing the Withdrawal Status History & Cancel Pending (SCRUM-20 & SCRUM-21)
    @GetMapping
    public String listWithdrawals(Model model) {
        model.addAttribute("withdrawals", requests);
        model.addAttribute("wallet", demoWallet);
        return "withdrawals/withdrawal-list";
    }

    @PostMapping("/{id}/cancel")
    public String cancelWithdrawal(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        for (WithdrawalRequest req : requests) {
            if (req.getWithdrawalId().equals(id) && "Pending Review".equals(req.getStatus())) {
                req.setStatus("Cancelled");
                demoWallet.setHeldBalance(demoWallet.getHeldBalance().subtract(req.getAmount()));
                demoWallet.setAvailableBalance(demoWallet.getAvailableBalance().add(req.getAmount()));
                redirectAttributes.addFlashAttribute("successMessage", "Withdrawal " + req.getReferenceId() + " cancelled. Held funds returned to Available Balance.");
                break;
            }
        }
        return "redirect:/withdrawals";
    }

    // 5. Linking the Bank Account View (SCRUM-18)
    @GetMapping("/bank-accounts")
    public String showBankAccounts(Model model) {
        model.addAttribute("linkedAccounts", linkedAccounts);
        return "withdrawals/bank-accounts";
    }

    @PostMapping("/bank-accounts")
    public String addBankAccount(@RequestParam String bankName,
                                 @RequestParam String accountNumber,
                                 @RequestParam String accountHolderName,
                                 RedirectAttributes redirectAttributes) {
        // M3-BR01: Name match check against verified legal name
        if (!"ALI BIN ABU".equalsIgnoreCase(accountHolderName.trim())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bank account name must match your registered IC name (ALI BIN ABU).");
            return "redirect:/withdrawals/bank-accounts";
        }
        String last4 = accountNumber.length() >= 4 ? accountNumber.substring(accountNumber.length() - 4) : accountNumber;
        linkedAccounts.add(new BankAccount((long) (linkedAccounts.size() + 1), bankName, "MYBANK", "**** " + last4, accountHolderName.toUpperCase(), "Verified"));
        redirectAttributes.addFlashAttribute("successMessage", "Bank account verified and linked successfully!");
        return "redirect:/withdrawals/bank-accounts";
    }

    // 6. Finance Officer Verification & CSV Export View (SCRUM-56 & SCRUM-57)
    @GetMapping("/finance")
    public String financeApprovals(Model model) {
        model.addAttribute("withdrawals", requests);
        return "withdrawals/finance-approvals";
    }

    @PostMapping("/finance/{id}/decision")
    public String decideWithdrawal(@PathVariable("id") Long id,
                                   @RequestParam String decision,
                                   @RequestParam(required = false) String comment,
                                   RedirectAttributes redirectAttributes) {
        for (WithdrawalRequest req : requests) {
            if (req.getWithdrawalId().equals(id) && "Pending Review".equals(req.getStatus())) {
                if ("APPROVE".equals(decision)) {
                    req.setStatus("Approved");
                    req.setOfficerComment("Approved by Finance Officer");
                    redirectAttributes.addFlashAttribute("successMessage", "Withdrawal " + req.getReferenceId() + " approved for bank transfer.");
                } else {
                    req.setStatus("Rejected");
                    req.setOfficerComment(comment != null && !comment.isBlank() ? comment : "Rejected during compliance review");
                    demoWallet.setHeldBalance(demoWallet.getHeldBalance().subtract(req.getAmount()));
                    demoWallet.setAvailableBalance(demoWallet.getAvailableBalance().add(req.getAmount()));
                    redirectAttributes.addFlashAttribute("successMessage", "Withdrawal " + req.getReferenceId() + " rejected and held funds released.");
                }
                break;
            }
        }
        return "redirect:/withdrawals/finance";
    }
}