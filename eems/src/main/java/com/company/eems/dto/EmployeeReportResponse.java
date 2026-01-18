package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeReportResponse {

    private String employeeId;
    private String employeeName;
    private String employeeEmail;
    private Long totalExpenses;
    private BigDecimal totalAmount;
    private Long submittedCount;
    private Long approvedCount;
    private Long rejectedCount;
    private Long paidCount;
    private BigDecimal totalPaidAmount;
}