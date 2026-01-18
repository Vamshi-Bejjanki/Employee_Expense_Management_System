package com.company.eems.controller;

import com.company.eems.dto.*;
import com.company.eems.service.ApprovalService;
import com.company.eems.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasRole('MANAGER')")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Get all expenses assigned to this manager
     * GET /api/manager/expenses
     */
    @GetMapping("/expenses")
    public ResponseEntity<List<ManagerExpenseResponse>> getMyAssignedExpenses() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        List<ManagerExpenseResponse> expenses = approvalService.getMyAssignedExpenses(managerId);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get pending expenses (SUBMITTED status)
     * GET /api/manager/expenses/pending
     */
    @GetMapping("/expenses/pending")
    public ResponseEntity<List<ManagerExpenseResponse>> getPendingExpenses() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        List<ManagerExpenseResponse> expenses = approvalService.getPendingExpenses(managerId);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expenses by status
     * GET /api/manager/expenses/status/{status}
     */
    @GetMapping("/expenses/status/{status}")
    public ResponseEntity<List<ManagerExpenseResponse>> getExpensesByStatus(@PathVariable String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        List<ManagerExpenseResponse> expenses = approvalService.getExpensesByStatus(managerId, status);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expense details
     * GET /api/manager/expenses/{expenseId}
     */
    @GetMapping("/expenses/{expenseId}")
    public ResponseEntity<ExpenseDetailResponse> getExpenseDetails(@PathVariable Long expenseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        ExpenseDetailResponse expense = approvalService.getExpenseDetails(managerId, expenseId);
        return ResponseEntity.ok(expense);
    }

    /**
     * Download expense proof
     * GET /api/manager/expenses/{expenseId}/proof
     */
    @GetMapping("/expenses/{expenseId}/proof")
    public ResponseEntity<Resource> downloadExpenseProof(@PathVariable Long expenseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        // Get expense to verify assignment and get filename
        ExpenseDetailResponse expense = approvalService.getExpenseDetails(managerId, expenseId);

        // Load file
        Resource resource = fileStorageService.loadExpenseProof(expense.getProofFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + expense.getProofFileName() + "\"")
                .body(resource);
    }

    /**
     * Approve an expense
     * POST /api/manager/approve
     */
    @PostMapping("/approve")
    public ResponseEntity<Map<String, Object>> approveExpense(@Valid @RequestBody ApproveExpenseRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        ApprovalResponse approval = approvalService.approveExpense(managerId, request.getExpenseId());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Expense approved successfully");
        response.put("approval", approval);

        return ResponseEntity.ok(response);
    }

    /**
     * Reject an expense
     * POST /api/manager/reject
     */
    @PostMapping("/reject")
    public ResponseEntity<Map<String, Object>> rejectExpense(@Valid @RequestBody RejectExpenseRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        ApprovalResponse approval = approvalService.rejectExpense(
                managerId, 
                request.getExpenseId(), 
                request.getRejectionReason()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Expense rejected successfully");
        response.put("approval", approval);

        return ResponseEntity.ok(response);
    }

    /**
     * Get manager statistics
     * GET /api/manager/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ManagerStatsResponse> getManagerStats() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerId = authentication.getName();

        ManagerStatsResponse stats = approvalService.getManagerStats(managerId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check for manager module
     * GET /api/manager/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Manager approval module is running");
        return ResponseEntity.ok(response);
    }
}