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
public class FinanceExpenseResponse {

    private Long id;
    
    // Employee Details
    private String employeeId;
    private String employeeName;
    private String employeeEmail;
    private String employeeUpiId;
    
    // Manager Details
    private String managerId;
    private String managerName;
    
    // Expense Details
    private BigDecimal amount;
    private String category;
    private LocalDate expenseDate;
    private String description;
    private String proofFileName;
    
    // Status
    private String expenseStatus;
    private String paymentStatus;
    
    // Timestamps
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime paidAt;
}