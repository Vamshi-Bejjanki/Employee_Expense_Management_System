package com.company.eems.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveExpenseRequest {

    @NotNull(message = "Expense ID is required")
    private Long expenseId;
}