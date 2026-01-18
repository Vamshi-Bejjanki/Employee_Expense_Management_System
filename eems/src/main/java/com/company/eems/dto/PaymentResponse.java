package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;
    private Long expenseId;
    private String processedBy;
    private String processedByName;
    private BigDecimal paidAmount;
    private String employeeUpiId;
    private String paymentProofFileName;
    private String paymentStatus;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}