package com.company.eems.controller;

import com.company.eems.dto.*;
import com.company.eems.entity.Expense;
import com.company.eems.service.ExcelExportService;
import com.company.eems.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private ExcelExportService excelExportService;

    /**
     * Get filtered expenses
     * POST /api/reports/expenses/filter
     */
    @PostMapping("/expenses/filter")
    public ResponseEntity<List<ExpenseResponse>> getFilteredExpenses(@RequestBody ExpenseReportRequest request) {
        List<Expense> expenses = reportService.getFilteredExpenses(request);
        List<ExpenseResponse> response = expenses.stream()
                .map(this::mapToExpenseResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Get category-wise report
     * GET /api/reports/category
     */
    @GetMapping("/category")
    public ResponseEntity<List<CategoryReportResponse>> getCategoryReport() {
        List<CategoryReportResponse> report = reportService.getCategoryReport();
        return ResponseEntity.ok(report);
    }

    /**
     * Get employee-wise report
     * GET /api/reports/employee
     */
    @GetMapping("/employee")
    public ResponseEntity<List<EmployeeReportResponse>> getEmployeeReport() {
        List<EmployeeReportResponse> report = reportService.getEmployeeReport();
        return ResponseEntity.ok(report);
    }

    /**
     * Get manager-wise report
     * GET /api/reports/manager
     */
    @GetMapping("/manager")
    public ResponseEntity<List<ManagerReportResponse>> getManagerReport() {
        List<ManagerReportResponse> report = reportService.getManagerReport();
        return ResponseEntity.ok(report);
    }

    /**
     * Get date range report
     * GET /api/reports/date-range
     */
    @GetMapping("/date-range")
    public ResponseEntity<DateRangeReportResponse> getDateRangeReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        DateRangeReportResponse report = reportService.getDateRangeReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    /**
     * Export all expenses to Excel
     * GET /api/reports/export/expenses
     */
    @GetMapping("/export/expenses")
    public ResponseEntity<byte[]> exportAllExpenses() throws IOException {
        List<Expense> expenses = reportService.getFilteredExpenses(new ExpenseReportRequest());
        byte[] excelData = excelExportService.exportExpensesToExcel(expenses);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "All_Expenses_Report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    /**
     * Export filtered expenses to Excel
     * POST /api/reports/export/expenses/filter
     */
    @PostMapping("/export/expenses/filter")
    public ResponseEntity<byte[]> exportFilteredExpenses(@RequestBody ExpenseReportRequest request) throws IOException {
        List<Expense> expenses = reportService.getFilteredExpenses(request);
        byte[] excelData = excelExportService.exportExpensesToExcel(expenses);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "Filtered_Expenses_Report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    /**
     * Export category report to Excel
     * GET /api/reports/export/category
     */
    @GetMapping("/export/category")
    public ResponseEntity<byte[]> exportCategoryReport() throws IOException {
        List<CategoryReportResponse> report = reportService.getCategoryReport();
        byte[] excelData = excelExportService.exportCategoryReportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "Category_Report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    /**
     * Export employee report to Excel
     * GET /api/reports/export/employee
     */
    @GetMapping("/export/employee")
    public ResponseEntity<byte[]> exportEmployeeReport() throws IOException {
        List<EmployeeReportResponse> report = reportService.getEmployeeReport();
        byte[] excelData = excelExportService.exportEmployeeReportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "Employee_Report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    /**
     * Export manager report to Excel
     * GET /api/reports/export/manager
     */
    @GetMapping("/export/manager")
    public ResponseEntity<byte[]> exportManagerReport() throws IOException {
        List<ManagerReportResponse> report = reportService.getManagerReport();
        byte[] excelData = excelExportService.exportManagerReportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "Manager_Report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    /**
     * Health check for reports module
     * GET /api/reports/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Reports module is running");
        return ResponseEntity.ok(response);
    }

    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setEmployeeId(expense.getEmployee().getEmployeeId());
        response.setEmployeeName(expense.getEmployee().getFullName());
        response.setManagerId(expense.getManager().getEmployeeId());
        response.setManagerName(expense.getManager().getFullName());
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setProofFileName(expense.getProofFileName());
        response.setStatus(expense.getStatus().toString());
        response.setSubmittedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());
        return response;
    }
}