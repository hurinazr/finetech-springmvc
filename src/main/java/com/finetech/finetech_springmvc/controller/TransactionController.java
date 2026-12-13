package com.finetech.finetech_springmvc.controller;

import com.finetech.finetech_springmvc.dto.TransactionFilterForm;
import com.finetech.finetech_springmvc.dto.WalletSummary;
import com.finetech.finetech_springmvc.dto.WalletTransaction;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final WalletSummary demoWallet = new WalletSummary(1L, new BigDecimal("8500.00"), new BigDecimal("6000.00"));
    private final List<WalletTransaction> allTransactions = new ArrayList<>();

    public TransactionController() {
        // The demo unchangeable ledger entries that are sorted newest first (M5-BR01)
        allTransactions.add(new WalletTransaction(106L, "WD-20261201-001", "Hold", new BigDecimal("-6000.00"), new BigDecimal("8500.00"), "Pending", LocalDateTime.of(2026, 12, 1, 14, 30)));
        allTransactions.add(new WalletTransaction(105L, "CLM-20261129-088", "Claim Payout", new BigDecimal("10000.00"), new BigDecimal("14500.00"), "Completed", LocalDateTime.of(2026, 11, 29, 10, 15)));
        allTransactions.add(new WalletTransaction(104L, "WD-20261128-002", "Withdrawal", new BigDecimal("-1200.00"), new BigDecimal("4500.00"), "Completed", LocalDateTime.of(2026, 11, 28, 16, 45)));
        allTransactions.add(new WalletTransaction(103L, "INV-20261115-019", "Reinvestment", new BigDecimal("-500.00"), new BigDecimal("5700.00"), "Completed", LocalDateTime.of(2026, 11, 15, 9, 20)));
        allTransactions.add(new WalletTransaction(102L, "DIV-20261031-042", "Dividend", new BigDecimal("1200.00"), new BigDecimal("6200.00"), "Completed", LocalDateTime.of(2026, 10, 31, 8, 0)));
        allTransactions.add(new WalletTransaction(101L, "CLM-20260918-012", "Claim Payout", new BigDecimal("5000.00"), new BigDecimal("5000.00"), "Completed", LocalDateTime.of(2026, 9, 18, 11, 40)));
    }

    // 1. The Default Transaction History & Balance View (SCRUM-33)
    @GetMapping
    public String viewTransactionHistory(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("wallet", demoWallet);
        model.addAttribute("filterForm", new TransactionFilterForm());
        model.addAttribute("transactions", allTransactions);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", 1);
        return "transactions/transaction-history";
    }

    // 2. The Function of Search & Filter Transactions (SCRUM-34)
    @GetMapping("/search")
    public String searchTransactions(@ModelAttribute("filterForm") TransactionFilterForm filterForm, Model model) {
        model.addAttribute("wallet", demoWallet);
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", 1);

        // Applying the M5-AC06: Validate Start Date <= End Date
        if (filterForm.getStartDate() != null && filterForm.getEndDate() != null
                && filterForm.getStartDate().isAfter(filterForm.getEndDate())) {
            model.addAttribute("errorMessage", "Start date cannot be later than end date.");
            model.addAttribute("transactions", allTransactions);
            return "transactions/transaction-history";
        }

        List<WalletTransaction> filtered = allTransactions.stream()
                .filter(tx -> {
                    LocalDate txDate = tx.getCreatedAt().toLocalDate();
                    boolean afterStart = (filterForm.getStartDate() == null) || !txDate.isBefore(filterForm.getStartDate());
                    boolean beforeEnd = (filterForm.getEndDate() == null) || !txDate.isAfter(filterForm.getEndDate());
                    boolean matchesType = "ALL".equalsIgnoreCase(filterForm.getType()) || tx.getType().equalsIgnoreCase(filterForm.getType());
                    boolean matchesStatus = "ALL".equalsIgnoreCase(filterForm.getStatus()) || tx.getStatus().equalsIgnoreCase(filterForm.getStatus());
                    return afterStart && beforeEnd && matchesType && matchesStatus;
                })
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            model.addAttribute("infoMessage", "No transactions found matching your search.");
        }

        model.addAttribute("transactions", filtered);
        return "transactions/transaction-history";
    }

    // 3.  The Official Monthly Statement Preview  (SCRUM-36)
    @GetMapping("/statement")
    public String viewMonthlyStatement(@RequestParam("statementMonth") String statementMonth, Model model) {
        YearMonth selectedMonth = YearMonth.parse(statementMonth);
        YearMonth twentyFourMonthsAgo = YearMonth.now().minusMonths(24);

        // Applying the M5-BR02 / M5-AC06: Reject statements older than 24 months
        if (selectedMonth.isBefore(twentyFourMonthsAgo)) {
            model.addAttribute("wallet", demoWallet);
            model.addAttribute("filterForm", new TransactionFilterForm());
            model.addAttribute("transactions", allTransactions);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("errorMessage", "Statements older than 24 months must be requested from Customer Support.");
            return "transactions/transaction-history";
        }

        List<WalletTransaction> monthlyTx = allTransactions.stream()
                .filter(tx -> YearMonth.from(tx.getCreatedAt()).equals(selectedMonth))
                .collect(Collectors.toList());

        model.addAttribute("statementMonth", statementMonth);
        model.addAttribute("transactions", monthlyTx);
        model.addAttribute("wallet", demoWallet);
        return "transactions/statement-preview";
    }
}