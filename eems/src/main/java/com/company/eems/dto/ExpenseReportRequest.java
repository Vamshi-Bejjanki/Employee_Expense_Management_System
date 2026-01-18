package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseReportRequest {

    private LocalDate startDate;
    private LocalDate endDate;
    private String status;  // SUBMITTED, APPROVED, REJECTED, PAID
    private String category;
    private String employeeId;
    private String managerId;
}