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
public class ExpenseResponse {

    private Long id;
    private String employeeId;
    private String employeeName;
    private String managerId;
    private String managerName;
    private BigDecimal amount;
    private String category;
    private LocalDate expenseDate;
    private String description;
    private String proofFileName;
    private String status;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
}