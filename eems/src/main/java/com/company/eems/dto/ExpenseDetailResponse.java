package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDetailResponse {

    private Long id;
    
    // Employee Details
    private EmployeeInfo employee;
    
    // Manager Details
    private ManagerInfo manager;
    
    // Expense Details
    private BigDecimal amount;
    private String category;
    private LocalDate expenseDate;
    private String description;
    private String proofFileName;
    private String proofFilePath;
    private String status;
    
    // Timestamps
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    
    // Approval Info (if applicable)
    private ApprovalInfo approvalInfo;
    
    // Payment Info (if applicable)
    private PaymentInfo paymentInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeInfo {
        private Long id;
        private String employeeId;
        private String fullName;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ManagerInfo {
        private Long id;
        private String employeeId;
        private String fullName;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApprovalInfo {
        private String status;
        private String rejectionReason;
        private LocalDateTime reviewedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        private BigDecimal paidAmount;
        private String paymentStatus;
        private LocalDateTime paidAt;
    }
}