package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DateRangeReportResponse {

    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalExpenses;
    private BigDecimal totalAmount;
    private Long submittedCount;
    private Long approvedCount;
    private Long rejectedCount;
    private Long paidCount;
    private BigDecimal totalPaidAmount;
}