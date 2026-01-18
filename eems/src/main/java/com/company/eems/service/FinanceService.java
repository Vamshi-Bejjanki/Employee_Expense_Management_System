package com.company.eems.service;

import com.company.eems.dto.ExpenseDetailResponse;
import com.company.eems.dto.FinanceExpenseResponse;
import com.company.eems.dto.FinanceStatsResponse;
import com.company.eems.dto.PaymentResponse;
import com.company.eems.entity.Approval;
import com.company.eems.entity.Expense;
import com.company.eems.entity.Payment;
import com.company.eems.entity.User;
import com.company.eems.exception.BadRequestException;
import com.company.eems.exception.ResourceNotFoundException;
import com.company.eems.repository.ApprovalRepository;
import com.company.eems.repository.ExpenseRepository;
import com.company.eems.repository.PaymentRepository;
import com.company.eems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FinanceService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<FinanceExpenseResponse> getApprovedExpenses() {
        List<Expense> expenses = expenseRepository.findByStatus(Expense.ExpenseStatus.APPROVED);
        return expenses.stream()
                .map(this::mapToFinanceExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FinanceExpenseResponse> getPendingPayments() {
        // Get APPROVED expenses that don't have payment yet
        List<Expense> approvedExpenses = expenseRepository.findByStatus(Expense.ExpenseStatus.APPROVED);
        return approvedExpenses.stream()
                .filter(expense -> !paymentRepository.existsByExpenseId(expense.getId()))
                .map(this::mapToFinanceExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FinanceExpenseResponse> getCompletedPayments() {
        List<Payment> payments = paymentRepository.findByPaymentStatus(Payment.PaymentStatus.COMPLETED);
        return payments.stream()
                .map(payment -> mapToFinanceExpenseResponse(payment.getExpense()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FinanceExpenseResponse> getPaymentsByStatus(String status) {
        Payment.PaymentStatus paymentStatus;
        try {
            paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment status: " + status + ". Must be one of: PENDING, COMPLETED, FAILED");
        }

        List<Payment> payments = paymentRepository.findByPaymentStatus(paymentStatus);
        return payments.stream()
                .map(payment -> mapToFinanceExpenseResponse(payment.getExpense()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExpenseDetailResponse getExpenseDetails(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Finance can only view APPROVED or PAID expenses
        if (expense.getStatus() != Expense.ExpenseStatus.APPROVED && 
            expense.getStatus() != Expense.ExpenseStatus.PAID) {
            throw new BadRequestException("Finance can only view approved or paid expenses");
        }

        return mapToExpenseDetailResponse(expense);
    }

    @Transactional
    public PaymentResponse processPayment(String financeUserId, Long expenseId, MultipartFile paymentProofFile) {
        // Step 1: Get finance user
        User financeUser = userRepository.findByEmployeeId(financeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Finance user", "employeeId", financeUserId));

        // Verify finance role
        if (!"FINANCE".equals(financeUser.getRole().getRoleName())) {
            throw new BadRequestException("Only finance users can process payments");
        }

        // Step 2: Get expense
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Step 3: Verify expense is APPROVED
        if (expense.getStatus() != Expense.ExpenseStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED expenses can be paid. Current status: " + expense.getStatus());
        }

        // Step 4: Check if already paid
        if (paymentRepository.existsByExpenseId(expenseId)) {
            throw new BadRequestException("This expense has already been paid");
        }

        // Step 5: Verify employee has UPI ID
        if (expense.getEmployee().getUpiId() == null || expense.getEmployee().getUpiId().trim().isEmpty()) {
            throw new BadRequestException("Employee does not have UPI ID. Cannot process payment.");
        }

        // Step 6: Store payment proof if provided
        String storedFileName = null;
        String originalFileName = null;
        if (paymentProofFile != null && !paymentProofFile.isEmpty()) {
            storedFileName = fileStorageService.storePaymentProof(paymentProofFile);
            originalFileName = paymentProofFile.getOriginalFilename();
        }

        // Step 7: Create payment record
        Payment payment = new Payment();
        payment.setExpense(expense);
        payment.setProcessedBy(financeUser);
        payment.setPaidAmount(expense.getAmount());
        payment.setEmployeeUpiId(expense.getEmployee().getUpiId());
        payment.setPaymentProofFilePath(storedFileName);
        payment.setPaymentProofFileName(originalFileName);
        payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Step 8: Update expense status to PAID
        expense.setStatus(Expense.ExpenseStatus.PAID);
        expenseRepository.save(expense);

        return mapToPaymentResponse(savedPayment);
    }

    @Transactional
    public PaymentResponse markPaymentFailed(String financeUserId, Long expenseId, String failureReason) {
        // Step 1: Get finance user
        User financeUser = userRepository.findByEmployeeId(financeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Finance user", "employeeId", financeUserId));

        // Step 2: Get expense
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Step 3: Verify expense is APPROVED
        if (expense.getStatus() != Expense.ExpenseStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED expenses can be marked as failed");
        }

        // Step 4: Check if already paid
        if (paymentRepository.existsByExpenseId(expenseId)) {
            throw new BadRequestException("This expense already has a payment record");
        }

        // Step 5: Create failed payment record
        Payment payment = new Payment();
        payment.setExpense(expense);
        payment.setProcessedBy(financeUser);
        payment.setPaidAmount(BigDecimal.ZERO);
        payment.setEmployeeUpiId(expense.getEmployee().getUpiId());
        payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
        payment.setPaidAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Note: Expense status remains APPROVED so it can be retried

        return mapToPaymentResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public FinanceStatsResponse getFinanceStats(String financeUserId) {
        User financeUser = userRepository.findByEmployeeId(financeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Finance user", "employeeId", financeUserId));

        FinanceStatsResponse stats = new FinanceStatsResponse();

        // Get all approved expenses
        List<Expense> approvedExpenses = expenseRepository.findByStatus(Expense.ExpenseStatus.APPROVED);
        
        // Get pending payments (approved but not paid)
        List<Expense> pendingPayments = approvedExpenses.stream()
                .filter(expense -> !paymentRepository.existsByExpenseId(expense.getId()))
                .collect(Collectors.toList());

        // Get completed and failed payments
        List<Payment> completedPayments = paymentRepository.findByPaymentStatus(Payment.PaymentStatus.COMPLETED);
        List<Payment> failedPayments = paymentRepository.findByPaymentStatus(Payment.PaymentStatus.FAILED);

        // Set counts
        stats.setTotalApprovedExpenses((long) approvedExpenses.size());
        stats.setPendingPayments((long) pendingPayments.size());
        stats.setCompletedPayments((long) completedPayments.size());
        stats.setFailedPayments((long) failedPayments.size());

        // Calculate amounts
        BigDecimal totalPending = pendingPayments.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = completedPayments.stream()
                .map(Payment::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalFailed = failedPayments.stream()
                .map(payment -> payment.getExpense().getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setTotalAmountPending(totalPending);
        stats.setTotalAmountPaid(totalPaid);
        stats.setTotalAmountFailed(totalFailed);

        // Payments processed by current user
        List<Payment> myPayments = paymentRepository.findByProcessedById(financeUser.getId());
        BigDecimal myAmount = myPayments.stream()
                .filter(p -> p.getPaymentStatus() == Payment.PaymentStatus.COMPLETED)
                .map(Payment::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setPaymentsProcessedByMe((long) myPayments.size());
        stats.setAmountProcessedByMe(myAmount);

        return stats;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String financeUserId) {
        User financeUser = userRepository.findByEmployeeId(financeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Finance user", "employeeId", financeUserId));

        List<Payment> payments = paymentRepository.findByProcessedById(financeUser.getId());
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    private FinanceExpenseResponse mapToFinanceExpenseResponse(Expense expense) {
        FinanceExpenseResponse response = new FinanceExpenseResponse();
        response.setId(expense.getId());

        // Employee details
        response.setEmployeeId(expense.getEmployee().getEmployeeId());
        response.setEmployeeName(expense.getEmployee().getFullName());
        response.setEmployeeEmail(expense.getEmployee().getEmail());
        response.setEmployeeUpiId(expense.getEmployee().getUpiId());

        // Manager details
        response.setManagerId(expense.getManager().getEmployeeId());
        response.setManagerName(expense.getManager().getFullName());

        // Expense details
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setProofFileName(expense.getProofFileName());

        // Status
        response.setExpenseStatus(expense.getStatus().toString());

        // Timestamps
        response.setSubmittedAt(expense.getCreatedAt());

        // Approved at
        approvalRepository.findByExpenseId(expense.getId()).ifPresent(approval -> {
            response.setApprovedAt(approval.getReviewedAt());
        });

        // Payment status and paid at
        paymentRepository.findByExpenseId(expense.getId()).ifPresent(payment -> {
            response.setPaymentStatus(payment.getPaymentStatus().toString());
            response.setPaidAt(payment.getPaidAt());
        });

        return response;
    }

    private ExpenseDetailResponse mapToExpenseDetailResponse(Expense expense) {
        ExpenseDetailResponse response = new ExpenseDetailResponse();
        response.setId(expense.getId());

        // Employee info
        ExpenseDetailResponse.EmployeeInfo employeeInfo = new ExpenseDetailResponse.EmployeeInfo();
        employeeInfo.setId(expense.getEmployee().getId());
        employeeInfo.setEmployeeId(expense.getEmployee().getEmployeeId());
        employeeInfo.setFullName(expense.getEmployee().getFullName());
        employeeInfo.setEmail(expense.getEmployee().getEmail());
        response.setEmployee(employeeInfo);

        // Manager info
        ExpenseDetailResponse.ManagerInfo managerInfo = new ExpenseDetailResponse.ManagerInfo();
        managerInfo.setId(expense.getManager().getId());
        managerInfo.setEmployeeId(expense.getManager().getEmployeeId());
        managerInfo.setFullName(expense.getManager().getFullName());
        managerInfo.setEmail(expense.getManager().getEmail());
        response.setManager(managerInfo);

        // Expense details
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setProofFileName(expense.getProofFileName());
        response.setProofFilePath(expense.getProofFilePath());
        response.setStatus(expense.getStatus().toString());
        response.setSubmittedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());

        // Approval info
        approvalRepository.findByExpenseId(expense.getId()).ifPresent(approval -> {
            ExpenseDetailResponse.ApprovalInfo approvalInfo = new ExpenseDetailResponse.ApprovalInfo();
            approvalInfo.setStatus(approval.getApprovalStatus().toString());
            approvalInfo.setRejectionReason(approval.getRejectionReason());
            approvalInfo.setReviewedAt(approval.getReviewedAt());
            response.setApprovalInfo(approvalInfo);
        });

        // Payment info
        paymentRepository.findByExpenseId(expense.getId()).ifPresent(payment -> {
            ExpenseDetailResponse.PaymentInfo paymentInfo = new ExpenseDetailResponse.PaymentInfo();
            paymentInfo.setPaidAmount(payment.getPaidAmount());
            paymentInfo.setPaymentStatus(payment.getPaymentStatus().toString());
            paymentInfo.setPaidAt(payment.getPaidAt());
            response.setPaymentInfo(paymentInfo);
        });

        return response;
    }

    private PaymentResponse mapToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setExpenseId(payment.getExpense().getId());
        response.setProcessedBy(payment.getProcessedBy().getEmployeeId());
        response.setProcessedByName(payment.getProcessedBy().getFullName());
        response.setPaidAmount(payment.getPaidAmount());
        response.setEmployeeUpiId(payment.getEmployeeUpiId());
        response.setPaymentProofFileName(payment.getPaymentProofFileName());
        response.setPaymentStatus(payment.getPaymentStatus().toString());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }
}