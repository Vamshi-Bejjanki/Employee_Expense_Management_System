package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerStatsResponse {

    private Long totalExpensesAssigned;
    private Long pendingApprovals;
    private Long approvedCount;
    private Long rejectedCount;
    
    private BigDecimal totalAmountPending;
    private BigDecimal totalAmountApproved;
    private BigDecimal totalAmountRejected;
}