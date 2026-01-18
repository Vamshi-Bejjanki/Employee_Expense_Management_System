package com.company.eems.service;

import com.company.eems.dto.*;
import com.company.eems.entity.Approval;
import com.company.eems.entity.Expense;
import com.company.eems.entity.User;
import com.company.eems.exception.BadRequestException;
import com.company.eems.exception.ResourceNotFoundException;
import com.company.eems.repository.ApprovalRepository;
import com.company.eems.repository.ExpenseRepository;
import com.company.eems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApprovalService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ManagerExpenseResponse> getMyAssignedExpenses(String managerId) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        // Verify manager role
        if (!"MANAGER".equals(manager.getRole().getRoleName())) {
            throw new BadRequestException("Only managers can view assigned expenses");
        }

        List<Expense> expenses = expenseRepository.findByManagerId(manager.getId());
        return expenses.stream()
                .map(this::mapToManagerExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ManagerExpenseResponse> getPendingExpenses(String managerId) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        List<Expense> expenses = expenseRepository.findByManagerIdAndStatus(
                manager.getId(), 
                Expense.ExpenseStatus.SUBMITTED
        );
        
        return expenses.stream()
                .map(this::mapToManagerExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ManagerExpenseResponse> getExpensesByStatus(String managerId, String status) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        Expense.ExpenseStatus expenseStatus;
        try {
            expenseStatus = Expense.ExpenseStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status + ". Must be one of: SUBMITTED, APPROVED, REJECTED, PAID");
        }

        List<Expense> expenses = expenseRepository.findByManagerIdAndStatus(manager.getId(), expenseStatus);
        return expenses.stream()
                .map(this::mapToManagerExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExpenseDetailResponse getExpenseDetails(String managerId, Long expenseId) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Verify this expense is assigned to this manager
        if (!expense.getManager().getId().equals(manager.getId())) {
            throw new BadRequestException("You can only view expenses assigned to you");
        }

        return mapToExpenseDetailResponse(expense);
    }

    @Transactional
    public ApprovalResponse approveExpense(String managerId, Long expenseId) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Step 1: Verify assignment
        if (!expense.getManager().getId().equals(manager.getId())) {
            throw new BadRequestException("You can only approve expenses assigned to you");
        }

        // Step 2: Verify status
        if (expense.getStatus() != Expense.ExpenseStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED expenses can be approved. Current status: " + expense.getStatus());
        }

        // Step 3: Check if already reviewed
        if (approvalRepository.existsByExpenseId(expenseId)) {
            throw new BadRequestException("This expense has already been reviewed");
        }

        // Step 4: Create approval record
        Approval approval = new Approval();
        approval.setExpense(expense);
        approval.setManager(manager);
        approval.setApprovalStatus(Approval.ApprovalStatus.APPROVED);
        approval.setRejectionReason(null);
        approval.setReviewedAt(LocalDateTime.now());

        Approval savedApproval = approvalRepository.save(approval);

        // Step 5: Update expense status
        expense.setStatus(Expense.ExpenseStatus.APPROVED);
        expenseRepository.save(expense);

        return mapToApprovalResponse(savedApproval);
    }

    @Transactional
    public ApprovalResponse rejectExpense(String managerId, Long expenseId, String rejectionReason) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Step 1: Verify assignment
        if (!expense.getManager().getId().equals(manager.getId())) {
            throw new BadRequestException("You can only reject expenses assigned to you");
        }

        // Step 2: Verify status
        if (expense.getStatus() != Expense.ExpenseStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED expenses can be rejected. Current status: " + expense.getStatus());
        }

        // Step 3: Check if already reviewed
        if (approvalRepository.existsByExpenseId(expenseId)) {
            throw new BadRequestException("This expense has already been reviewed");
        }

        // Step 4: Validate rejection reason
        if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
            throw new BadRequestException("Rejection reason is required");
        }

        if (rejectionReason.trim().length() < 10) {
            throw new BadRequestException("Rejection reason must be at least 10 characters");
        }

        // Step 5: Create approval record with rejection
        Approval approval = new Approval();
        approval.setExpense(expense);
        approval.setManager(manager);
        approval.setApprovalStatus(Approval.ApprovalStatus.REJECTED);
        approval.setRejectionReason(rejectionReason.trim());
        approval.setReviewedAt(LocalDateTime.now());

        Approval savedApproval = approvalRepository.save(approval);

        // Step 6: Update expense status
        expense.setStatus(Expense.ExpenseStatus.REJECTED);
        expenseRepository.save(expense);

        return mapToApprovalResponse(savedApproval);
    }

    @Transactional(readOnly = true)
    public ManagerStatsResponse getManagerStats(String managerId) {
        User manager = userRepository.findByEmployeeId(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "employeeId", managerId));

        ManagerStatsResponse stats = new ManagerStatsResponse();

        // Get all expenses assigned to this manager
        List<Expense> allExpenses = expenseRepository.findByManagerId(manager.getId());
        List<Expense> pendingExpenses = expenseRepository.findByManagerIdAndStatus(manager.getId(), Expense.ExpenseStatus.SUBMITTED);
        List<Expense> approvedExpenses = expenseRepository.findByManagerIdAndStatus(manager.getId(), Expense.ExpenseStatus.APPROVED);
        List<Expense> rejectedExpenses = expenseRepository.findByManagerIdAndStatus(manager.getId(), Expense.ExpenseStatus.REJECTED);

        stats.setTotalExpensesAssigned((long) allExpenses.size());
        stats.setPendingApprovals((long) pendingExpenses.size());
        stats.setApprovedCount((long) approvedExpenses.size());
        stats.setRejectedCount((long) rejectedExpenses.size());

        // Calculate amounts
        BigDecimal totalPending = pendingExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalApproved = approvedExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRejected = rejectedExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setTotalAmountPending(totalPending);
        stats.setTotalAmountApproved(totalApproved);
        stats.setTotalAmountRejected(totalRejected);

        return stats;
    }

    private ManagerExpenseResponse mapToManagerExpenseResponse(Expense expense) {
        ManagerExpenseResponse response = new ManagerExpenseResponse();
        response.setId(expense.getId());
        
        // Employee details
        response.setEmployeeId(expense.getEmployee().getEmployeeId());
        response.setEmployeeName(expense.getEmployee().getFullName());
        response.setEmployeeEmail(expense.getEmployee().getEmail());
        
        // Expense details
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setProofFileName(expense.getProofFileName());
        
        // Status
        response.setStatus(expense.getStatus().toString());
        
        // Timestamps
        response.setSubmittedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());
        
        // Approval info (if exists)
        approvalRepository.findByExpenseId(expense.getId()).ifPresent(approval -> {
            response.setApprovalStatus(approval.getApprovalStatus().toString());
            response.setRejectionReason(approval.getRejectionReason());
            response.setReviewedAt(approval.getReviewedAt());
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

        // Approval info (if exists)
        approvalRepository.findByExpenseId(expense.getId()).ifPresent(approval -> {
            ExpenseDetailResponse.ApprovalInfo approvalInfo = new ExpenseDetailResponse.ApprovalInfo();
            approvalInfo.setStatus(approval.getApprovalStatus().toString());
            approvalInfo.setRejectionReason(approval.getRejectionReason());
            approvalInfo.setReviewedAt(approval.getReviewedAt());
            response.setApprovalInfo(approvalInfo);
        });

        // Payment info will be null (set by Finance module)
        response.setPaymentInfo(null);

        return response;
    }

    private ApprovalResponse mapToApprovalResponse(Approval approval) {
        ApprovalResponse response = new ApprovalResponse();
        response.setId(approval.getId());
        response.setExpenseId(approval.getExpense().getId());
        response.setManagerId(approval.getManager().getEmployeeId());
        response.setManagerName(approval.getManager().getFullName());
        response.setApprovalStatus(approval.getApprovalStatus().toString());
        response.setRejectionReason(approval.getRejectionReason());
        response.setReviewedAt(approval.getReviewedAt());
        response.setCreatedAt(approval.getCreatedAt());
        return response;
    }
}