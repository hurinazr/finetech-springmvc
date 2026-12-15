package com.finetech.finetech_springmvc.service;

import com.finetech.finetech_springmvc.dto.PayoutForm;
import com.finetech.finetech_springmvc.dto.PayoutRecord;
import com.finetech.finetech_springmvc.dto.ReconciliationBatchDto;
import com.finetech.finetech_springmvc.dto.Wallet;
import com.finetech.finetech_springmvc.dto.WalletTransaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PayoutReconciliationService {

    private record WalletEntry(Wallet wallet, String ownerNric, boolean active, boolean kycVerified) {}
    public record AuditEntry(Long auditId, String entityType, Long entityId, String action,
                             String actor, LocalDateTime timestamp, String sha256Hash) {}

    private final AtomicLong payoutSeq = new AtomicLong(100);
    private final AtomicLong batchSeq = new AtomicLong(1);
    private final AtomicLong txSeq = new AtomicLong(500);
    private final AtomicLong auditSeq = new AtomicLong(1);

    private final Map<Long, PayoutRecord> payouts = new ConcurrentHashMap<>();
    private final Map<Long, ReconciliationBatchDto> batches = new ConcurrentHashMap<>();
    private final Map<Long, WalletEntry> wallets = new ConcurrentHashMap<>();
    private final List<WalletTransaction> walletTransactions = Collections.synchronizedList(new ArrayList<>());
    private final List<AuditEntry> auditLogs = Collections.synchronizedList(new ArrayList<>());

    public PayoutReconciliationService() {
        Wallet w1 = new Wallet(1001L, 1L, new BigDecimal("500.00"), BigDecimal.ZERO);
        wallets.put(1001L, new WalletEntry(w1, "050921-10-1234", true, true));

        Wallet w2 = new Wallet(1002L, 2L, new BigDecimal("250.00"), BigDecimal.ZERO);
        wallets.put(1002L, new WalletEntry(w2, "990101-14-5678", false, true));
    }

    public PayoutRecord createPayout(PayoutForm form, String claimOfficer) {
        if (form.getClaimId() == null || form.getClaimId().isBlank()
                || form.getClaimantNric() == null || form.getClaimantNric().isBlank()
                || form.getWalletId() == null
                || form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Claim ID, NRIC, wallet ID, and positive amount are required.");
        }

        String claimId = form.getClaimId().trim();
        boolean duplicate = payouts.values().stream()
                .anyMatch(p -> claimId.equalsIgnoreCase(p.getClaimId()) && !"CANCELLED".equals(p.getStatus()));
        if (duplicate) {
            throw new IllegalArgumentException("Duplicate payout detected for this claim");
        }

        WalletEntry entry = wallets.get(form.getWalletId());
        if (entry == null || !entry.active() || !entry.kycVerified()
                || !entry.ownerNric().equalsIgnoreCase(form.getClaimantNric().trim())) {
            throw new IllegalArgumentException(
                    "Wallet holder identity does not match claimant NRIC or wallet is inactive");
        }

        PayoutRecord record = new PayoutRecord();
        record.setPayoutId(payoutSeq.incrementAndGet());
        record.setClaimId(claimId);
        record.setClaimantNric(form.getClaimantNric().trim());
        record.setWalletId(form.getWalletId());
        record.setAmount(form.getAmount().setScale(2, RoundingMode.HALF_UP));
        record.setStatus("PENDING_APPROVAL");
        record.setCreatedBy(claimOfficer);
        record.setRemarks(form.getRemarks());
        record.setSettlementDate(LocalDate.now());
        record.setCreatedAt(LocalDateTime.now());

        payouts.put(record.getPayoutId(), record);
        logAudit("PAYOUT", record.getPayoutId(), "CREATE_PENDING_APPROVAL", claimOfficer,
                record.getClaimId() + ":" + record.getAmount());
        return record;
    }

    public PayoutRecord cancelPayout(Long payoutId, String actor, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cancellation reason is required.");
        }
        PayoutRecord record = getPayout(payoutId);
        if (!record.canBeCancelled()) {
            throw new IllegalStateException("Cannot cancel an authorized or completed payout");
        }
        record.setStatus("CANCELLED");
        record.setRemarks("CANCELLED: " + reason.trim());
        logAudit("PAYOUT", payoutId, "CANCELLED", actor, reason.trim());
        return record;
    }

    public PayoutRecord reviewByFinance(Long payoutId, String financeOfficer, boolean approve, String reason) {
        PayoutRecord record = getPayout(payoutId);
        if ("FLAGGED_SUSPICIOUS".equals(record.getStatus())) {
            throw new IllegalStateException("Transaction is quarantined (FLAGGED_SUSPICIOUS) and locked.");
        }
        if (!"PENDING_APPROVAL".equals(record.getStatus())) {
            throw new IllegalStateException("Only PENDING_APPROVAL payouts can be reviewed by Finance.");
        }
        if (financeOfficer.equalsIgnoreCase(record.getCreatedBy())) {
            throw new IllegalStateException("Segregation of Duties Violation: Maker cannot approve own payout.");
        }

        if (!approve) {
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("Rejection reason is required.");
            }
            record.setStatus("REJECTED");
            record.setApprovedBy(financeOfficer);
            record.setRemarks("REJECTED: " + reason.trim());
            logAudit("PAYOUT", payoutId, "REJECTED_BY_FINANCE", financeOfficer, reason.trim());
            return record;
        }

        if (record.isHighValue()) {
            record.setStatus("PENDING_MANAGER_APPROVAL");
            logAudit("PAYOUT", payoutId, "ESCALATED_TO_MANAGER", financeOfficer,
                    "Amount RM " + record.getAmount() + " > RM 10,000.00");
            return record;
        }

        return disbursePayout(record, financeOfficer);
    }

    public PayoutRecord decideHighValue(Long payoutId, String manager, boolean approve, String justification) {
        PayoutRecord record = getPayout(payoutId);
        if (!"PENDING_MANAGER_APPROVAL".equals(record.getStatus())) {
            throw new IllegalStateException("Payout is not in PENDING_MANAGER_APPROVAL status.");
        }
        if (manager.equalsIgnoreCase(record.getCreatedBy())) {
            throw new IllegalStateException("Segregation of Duties Violation: Maker cannot approve own payout.");
        }

        if (!approve) {
            if (justification == null || justification.isBlank()) {
                throw new IllegalArgumentException("Manager rejection justification is required.");
            }
            record.setStatus("REJECTED_BY_MANAGER");
            record.setApprovedBy(manager);
            record.setRemarks("REJECTED_BY_MANAGER: " + justification.trim());
            logAudit("PAYOUT", payoutId, "REJECTED_BY_MANAGER", manager, justification.trim());
            return record;
        }

        return disbursePayout(record, manager);
    }

    public PayoutRecord flagSuspicious(Long payoutId, String financeOfficer, String remark) {
        if (remark == null || remark.isBlank()) {
            throw new IllegalArgumentException("Mandatory investigation remark required before flagging");
        }
        PayoutRecord record = getPayout(payoutId);
        if ("DISBURSED".equals(record.getStatus()) || "CANCELLED".equals(record.getStatus())) {
            throw new IllegalStateException("Cannot flag a completed or cancelled payout.");
        }
        record.setStatus("FLAGGED_SUSPICIOUS");
        record.setRemarks("SUSPICIOUS: " + remark.trim());
        logAudit("PAYOUT", payoutId, "FLAGGED_SUSPICIOUS", financeOfficer, remark.trim());
        return record;
    }

    private PayoutRecord disbursePayout(PayoutRecord record, String approver) {
        WalletEntry entry = wallets.get(record.getWalletId());
        if (entry == null || !entry.active()) {
            throw new IllegalStateException("Destination wallet is unavailable or inactive.");
        }
        BigDecimal newBalance = entry.wallet().getAvailableBalance()
                .add(record.getAmount())
                .setScale(2, RoundingMode.HALF_UP);
        entry.wallet().setAvailableBalance(newBalance);

        walletTransactions.add(new WalletTransaction(
                txSeq.incrementAndGet(),
                record.getClaimId(),
                "Claim Payout",
                record.getAmount(),
                newBalance,
                "Completed",
                LocalDateTime.now()
        ));

        record.setApprovedBy(approver);
        record.setStatus("DISBURSED");
        record.setDisbursedAt(LocalDateTime.now());
        logAudit("PAYOUT", record.getPayoutId(), "DISBURSED", approver,
                "Wallet=" + record.getWalletId() + ",NewBalance=" + newBalance);
        return record;
    }

    public ReconciliationBatchDto reconcile(LocalDate settlementDate, BigDecimal reportedWalletTotal, String financeOfficer) {
        if (settlementDate == null) {
            throw new IllegalArgumentException("Settlement date is required.");
        }
        if (settlementDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Settlement date cannot be in the future.");
        }

        BigDecimal ledgerTotal = payouts.values().stream()
                .filter(p -> "DISBURSED".equals(p.getStatus()) && settlementDate.equals(p.getSettlementDate()))
                .map(PayoutRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal walletTotal = (reportedWalletTotal != null ? reportedWalletTotal : ledgerTotal)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal variance = ledgerTotal.subtract(walletTotal).setScale(2, RoundingMode.HALF_UP);
        String status = variance.compareTo(BigDecimal.ZERO) == 0 ? "RECONCILED" : "UNRECONCILED";

        ReconciliationBatchDto batch = new ReconciliationBatchDto();
        batch.setBatchId(batchSeq.incrementAndGet());
        batch.setSettlementDate(settlementDate);
        batch.setLedgerTotal(ledgerTotal);
        batch.setWalletTotal(walletTotal);
        batch.setVarianceAmount(variance);
        batch.setStatus(status);
        batch.setReconciledBy(financeOfficer);
        batch.setReconciledAt(LocalDateTime.now());

        batches.put(batch.getBatchId(), batch);

        if ("RECONCILED".equals(status)) {
            payouts.values().stream()
                    .filter(p -> "DISBURSED".equals(p.getStatus()) && settlementDate.equals(p.getSettlementDate()))
                    .forEach(p -> p.setBatchId(batch.getBatchId()));
        }

        logAudit("RECONCILIATION_BATCH", batch.getBatchId(), "RECONCILE_" + status,
                financeOfficer, settlementDate + ":variance=" + variance);
        return batch;
    }

    public PayoutRecord getPayout(Long id) {
        PayoutRecord r = payouts.get(id);
        if (r == null) throw new IllegalArgumentException("Payout not found: " + id);
        return r;
    }

    public List<PayoutRecord> getAllPayouts() {
        return payouts.values().stream()
                .sorted(Comparator.comparing(PayoutRecord::getPayoutId).reversed())
                .toList();
    }

    public List<PayoutRecord> getPayoutsByDate(LocalDate date) {
        return payouts.values().stream()
                .filter(p -> date.equals(p.getSettlementDate()))
                .sorted(Comparator.comparing(PayoutRecord::getPayoutId).reversed())
                .toList();
    }

    public List<ReconciliationBatchDto> getBatches() {
        return batches.values().stream()
                .sorted(Comparator.comparing(ReconciliationBatchDto::getBatchId).reversed())
                .toList();
    }

    public ReconciliationBatchDto getBatch(Long id) {
        ReconciliationBatchDto b = batches.get(id);
        if (b == null) throw new IllegalArgumentException("Batch not found: " + id);
        return b;
    }

    public List<AuditEntry> getAuditLogs() {
        return List.copyOf(auditLogs);
    }

    private void logAudit(String entityType, Long entityId, String action, String actor, String detail) {
        LocalDateTime now = LocalDateTime.now();
        String raw = entityType + "|" + entityId + "|" + action + "|" + actor + "|" + now + "|" + detail;
        auditLogs.add(new AuditEntry(auditSeq.incrementAndGet(), entityType, entityId, action, actor, now, sha256(raw)));
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}