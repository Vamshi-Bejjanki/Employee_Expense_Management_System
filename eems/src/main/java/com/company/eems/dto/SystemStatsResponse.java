package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatsResponse {

    private UserStats userStats;
    private ExpenseStats expenseStats;
    private List<CategoryExpense> categoryWiseExpenses;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserStats {
        private Long totalUsers;
        private Long activeUsers;
        private Long pendingSignups;
        private Map<String, Long> usersByRole;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpenseStats {
        private Long totalExpenses;
        private Long submittedExpenses;
        private Long approvedExpenses;
        private Long rejectedExpenses;
        private Long paidExpenses;
        private BigDecimal totalApprovedAmount;
        private BigDecimal totalPaidAmount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryExpense {
        private String category;
        private BigDecimal totalAmount;
        private Long count;
    }
}