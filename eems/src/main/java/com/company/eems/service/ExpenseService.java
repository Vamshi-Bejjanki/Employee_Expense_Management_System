package com.company.eems.service;

import com.company.eems.dto.CreateExpenseRequest;
import com.company.eems.dto.ExpenseDetailResponse;
import com.company.eems.dto.ExpenseResponse;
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

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Transactional
    public ExpenseResponse createExpense(String employeeId, CreateExpenseRequest request, MultipartFile proofFile) {
        // Step 1: Get employee
        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeId", employeeId));

        // Verify employee role
        if (!"EMPLOYEE".equals(employee.getRole().getRoleName())) {
            throw new BadRequestException("Only employees can submit expenses");
        }

        // Step 2: Get manager
        User manager = userRepository.findById(request.getManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", request.getManagerId()));

        // Verify manager role
        if (!"MANAGER".equals(manager.getRole().getRoleName())) {
            throw new BadRequestException("Selected user is not a manager");
        }

        // Verify manager is active
        if (!manager.getIsActive()) {
            throw new BadRequestException("Selected manager is not active");
        }

        // Step 3: Validate proof file
        if (proofFile == null || proofFile.isEmpty()) {
            throw new BadRequestException("Proof file is required");
        }

        // Validate file size (already configured in application.properties, but double-check)
        long maxFileSize = 10 * 1024 * 1024; // 10MB
        if (proofFile.getSize() > maxFileSize) {
            throw new BadRequestException("File size exceeds maximum limit of 10MB");
        }

        // Step 4: Store proof file
        String storedFileName = fileStorageService.storeExpenseProof(proofFile);

        // Step 5: Create expense
        Expense expense = new Expense();
        expense.setEmployee(employee);
        expense.setManager(manager);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setProofFileName(proofFile.getOriginalFilename());
        expense.setProofFilePath(storedFileName);
        expense.setStatus(Expense.ExpenseStatus.SUBMITTED);

        Expense savedExpense = expenseRepository.save(expense);

        return mapToExpenseResponse(savedExpense);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getMyExpenses(String employeeId) {
        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeId", employeeId));

        List<Expense> expenses = expenseRepository.findByEmployeeId(employee.getId());
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getMyExpensesByStatus(String employeeId, String status) {
        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeId", employeeId));

        Expense.ExpenseStatus expenseStatus;
        try {
            expenseStatus = Expense.ExpenseStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status + ". Must be one of: SUBMITTED, APPROVED, REJECTED, PAID");
        }

        List<Expense> expenses = expenseRepository.findByEmployeeIdAndStatus(employee.getId(), expenseStatus);
        return expenses.stream()
                .map(this::mapToExpenseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExpenseDetailResponse getExpenseDetails(String employeeId, Long expenseId) {
        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeId", employeeId));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Verify ownership
        if (!expense.getEmployee().getId().equals(employee.getId())) {
            throw new BadRequestException("You can only view your own expenses");
        }

        return mapToExpenseDetailResponse(expense);
    }

    @Transactional
    public void deleteExpense(String employeeId, Long expenseId) {
        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeId", employeeId));

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Verify ownership
        if (!expense.getEmployee().getId().equals(employee.getId())) {
            throw new BadRequestException("You can only delete your own expenses");
        }

        // Can only delete SUBMITTED expenses
        if (expense.getStatus() != Expense.ExpenseStatus.SUBMITTED) {
            throw new BadRequestException("You can only delete expenses that are in SUBMITTED status. Current status: " + expense.getStatus());
        }

        // Delete proof file
        if (expense.getProofFilePath() != null) {
            fileStorageService.deleteExpenseProof(expense.getProofFilePath());
        }

        expenseRepository.delete(expense);
    }

    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setEmployeeId(expense.getEmployee().getEmployeeId());
        response.setEmployeeName(expense.getEmployee().getFullName());
        response.setManagerId(expense.getManager().getEmployeeId());
        response.setManagerName(expense.getManager().getFullName());
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setProofFileName(expense.getProofFileName());
        response.setStatus(expense.getStatus().toString());
        response.setSubmittedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());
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

        // Payment info (if exists)
        paymentRepository.findByExpenseId(expense.getId()).ifPresent(payment -> {
            ExpenseDetailResponse.PaymentInfo paymentInfo = new ExpenseDetailResponse.PaymentInfo();
            paymentInfo.setPaidAmount(payment.getPaidAmount());
            paymentInfo.setPaymentStatus(payment.getPaymentStatus().toString());
            paymentInfo.setPaidAt(payment.getPaidAt());
            response.setPaymentInfo(paymentInfo);
        });

        return response;
    }
}