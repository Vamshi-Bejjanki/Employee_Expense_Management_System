package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceStatsResponse {

    private Long totalApprovedExpenses;
    private Long pendingPayments;
    private Long completedPayments;
    private Long failedPayments;
    
    private BigDecimal totalAmountPending;
    private BigDecimal totalAmountPaid;
    private BigDecimal totalAmountFailed;
    
    private Long paymentsProcessedByMe;
    private BigDecimal amountProcessedByMe;
}