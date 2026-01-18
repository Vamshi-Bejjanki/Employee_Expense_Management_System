package com.company.eems.controller;

import com.company.eems.dto.ExpenseDetailResponse;
import com.company.eems.dto.FinanceExpenseResponse;
import com.company.eems.dto.FinanceStatsResponse;
import com.company.eems.dto.PaymentResponse;
import com.company.eems.service.FinanceService;
import com.company.eems.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@PreAuthorize("hasRole('FINANCE')")
public class FinanceController {

    @Autowired
    private FinanceService financeService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Get all approved expenses
     * GET /api/finance/expenses/approved
     */
    @GetMapping("/expenses/approved")
    public ResponseEntity<List<FinanceExpenseResponse>> getApprovedExpenses() {
        List<FinanceExpenseResponse> expenses = financeService.getApprovedExpenses();
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get pending payments (approved but not paid)
     * GET /api/finance/expenses/pending
     */
    @GetMapping("/expenses/pending")
    public ResponseEntity<List<FinanceExpenseResponse>> getPendingPayments() {
        List<FinanceExpenseResponse> expenses = financeService.getPendingPayments();
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get completed payments
     * GET /api/finance/expenses/completed
     */
    @GetMapping("/expenses/completed")
    public ResponseEntity<List<FinanceExpenseResponse>> getCompletedPayments() {
        List<FinanceExpenseResponse> expenses = financeService.getCompletedPayments();
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get payments by status
     * GET /api/finance/payments/status/{status}
     */
    @GetMapping("/payments/status/{status}")
    public ResponseEntity<List<FinanceExpenseResponse>> getPaymentsByStatus(@PathVariable String status) {
        List<FinanceExpenseResponse> expenses = financeService.getPaymentsByStatus(status);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expense details
     * GET /api/finance/expenses/{expenseId}
     */
    @GetMapping("/expenses/{expenseId}")
    public ResponseEntity<ExpenseDetailResponse> getExpenseDetails(@PathVariable Long expenseId) {
        ExpenseDetailResponse expense = financeService.getExpenseDetails(expenseId);
        return ResponseEntity.ok(expense);
    }

    /**
     * Download expense proof
     * GET /api/finance/expenses/{expenseId}/proof
     */
    @GetMapping("/expenses/{expenseId}/proof")
    public ResponseEntity<Resource> downloadExpenseProof(@PathVariable Long expenseId) {
        // Get expense to verify and get filename
        ExpenseDetailResponse expense = financeService.getExpenseDetails(expenseId);

        // Load file
        Resource resource = fileStorageService.loadExpenseProof(expense.getProofFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + expense.getProofFileName() + "\"")
                .body(resource);
    }

    /**
     * Process payment
     * POST /api/finance/pay
     */
    @PostMapping(value = "/pay", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> processPayment(
            @RequestParam("expenseId") Long expenseId,
            @RequestParam(value = "paymentProof", required = false) MultipartFile paymentProofFile) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String financeUserId = authentication.getName();

        PaymentResponse payment = financeService.processPayment(financeUserId, expenseId, paymentProofFile);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment processed successfully");
        response.put("payment", payment);

        return ResponseEntity.ok(response);
    }

    /**
     * Mark payment as failed
     * POST /api/finance/mark-failed/{expenseId}
     */
    @PostMapping("/mark-failed/{expenseId}")
    public ResponseEntity<Map<String, Object>> markPaymentFailed(
            @PathVariable Long expenseId,
            @RequestParam(required = false) String failureReason) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String financeUserId = authentication.getName();

        PaymentResponse payment = financeService.markPaymentFailed(financeUserId, expenseId, failureReason);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment marked as failed");
        response.put("payment", payment);

        return ResponseEntity.ok(response);
    }

    /**
     * Get my payment history
     * GET /api/finance/my-payments
     */
    @GetMapping("/my-payments")
    public ResponseEntity<List<PaymentResponse>> getMyPayments() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String financeUserId = authentication.getName();

        List<PaymentResponse> payments = financeService.getMyPayments(financeUserId);
        return ResponseEntity.ok(payments);
    }

    /**
     * Get finance statistics
     * GET /api/finance/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<FinanceStatsResponse> getFinanceStats() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String financeUserId = authentication.getName();

        FinanceStatsResponse stats = financeService.getFinanceStats(financeUserId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Download payment proof
     * GET /api/finance/payments/{paymentId}/proof
     */
    @GetMapping("/payments/{paymentId}/proof")
    public ResponseEntity<Resource> downloadPaymentProof(@PathVariable Long paymentId) {
        // This would require getting payment details first
        // For now, simplified version
        throw new UnsupportedOperationException("Payment proof download not yet implemented");
    }

    /**
     * Health check for finance module
     * GET /api/finance/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Finance module is running");
        return ResponseEntity.ok(response);
    }
}