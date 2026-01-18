package com.company.eems.controller;

import com.company.eems.dto.CreateExpenseRequest;
import com.company.eems.dto.ExpenseDetailResponse;
import com.company.eems.dto.ExpenseResponse;
import com.company.eems.service.ExpenseService;
import com.company.eems.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/employee/expenses")
@PreAuthorize("hasRole('EMPLOYEE')")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Create a new expense
     * POST /api/employee/expenses
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createExpense(
            @RequestParam("amount") String amount,
            @RequestParam("category") String category,
            @RequestParam("expenseDate") String expenseDate,
            @RequestParam("description") String description,
            @RequestParam("managerId") Long managerId,
            @RequestParam("proofFile") MultipartFile proofFile) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        // Create request object
        CreateExpenseRequest request = new CreateExpenseRequest();
        request.setAmount(new java.math.BigDecimal(amount));
        request.setCategory(category);
        request.setExpenseDate(java.time.LocalDate.parse(expenseDate));
        request.setDescription(description);
        request.setManagerId(managerId);

        ExpenseResponse expense = expenseService.createExpense(employeeId, request, proofFile);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Expense submitted successfully");
        response.put("expense", expense);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get all my expenses
     * GET /api/employee/expenses
     */
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getMyExpenses() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        List<ExpenseResponse> expenses = expenseService.getMyExpenses(employeeId);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get my expenses by status
     * GET /api/employee/expenses/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ExpenseResponse>> getMyExpensesByStatus(@PathVariable String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        List<ExpenseResponse> expenses = expenseService.getMyExpensesByStatus(employeeId, status);
        return ResponseEntity.ok(expenses);
    }

    /**
     * Get expense details
     * GET /api/employee/expenses/{expenseId}
     */
    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseDetailResponse> getExpenseDetails(@PathVariable Long expenseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        ExpenseDetailResponse expense = expenseService.getExpenseDetails(employeeId, expenseId);
        return ResponseEntity.ok(expense);
    }

    /**
     * Delete expense (only SUBMITTED status)
     * DELETE /api/employee/expenses/{expenseId}
     */
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Map<String, String>> deleteExpense(@PathVariable Long expenseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        expenseService.deleteExpense(employeeId, expenseId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense deleted successfully");
        response.put("expenseId", expenseId.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Download expense proof
     * GET /api/employee/expenses/{expenseId}/proof
     */
    @GetMapping("/{expenseId}/proof")
    public ResponseEntity<Resource> downloadExpenseProof(@PathVariable Long expenseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();

        // Get expense to verify ownership and get filename
        ExpenseDetailResponse expense = expenseService.getExpenseDetails(employeeId, expenseId);

        // Load file
        Resource resource = fileStorageService.loadExpenseProof(expense.getProofFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + expense.getProofFileName() + "\"")
                .body(resource);
    }

    /**
     * Health check for expense module
     * GET /api/employee/expenses/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Employee expense module is running");
        return ResponseEntity.ok(response);
    }
}