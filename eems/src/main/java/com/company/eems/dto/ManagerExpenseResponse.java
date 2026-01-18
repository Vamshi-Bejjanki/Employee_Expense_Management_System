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
public class ManagerExpenseResponse {

    private Long id;
    
    // Employee Details
    private String employeeId;
    private String employeeName;
    private String employeeEmail;
    
    // Expense Details
    private BigDecimal amount;
    private String category;
    private LocalDate expenseDate;
    private String description;
    private String proofFileName;
    
    // Status
    private String status;
    
    // Timestamps
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    
    // Approval Info (if reviewed)
    private String approvalStatus;
    private String rejectionReason;
    private LocalDateTime reviewedAt;
}