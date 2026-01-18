package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerReportResponse {

    private String managerId;
    private String managerName;
    private String managerEmail;
    private Long totalExpensesReviewed;
    private Long approvedCount;
    private Long rejectedCount;
    private BigDecimal totalApprovedAmount;
    private BigDecimal totalRejectedAmount;
    private Double approvalRate;
}