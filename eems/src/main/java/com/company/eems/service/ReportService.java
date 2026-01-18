package com.company.eems.service;

import com.company.eems.dto.*;
import com.company.eems.entity.Approval;
import com.company.eems.entity.Expense;
import com.company.eems.entity.Payment;
import com.company.eems.entity.User;
import com.company.eems.exception.BadRequestException;
import com.company.eems.repository.ApprovalRepository;
import com.company.eems.repository.ExpenseRepository;
import com.company.eems.repository.PaymentRepository;
import com.company.eems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<Expense> getFilteredExpenses(ExpenseReportRequest request) {
        List<Expense> expenses = expenseRepository.findAll();

        // Apply filters
        if (request.getStartDate() != null && request.getEndDate() != null) {
            expenses = expenses.stream()
                    .filter(e -> !e.getExpenseDate().isBefore(request.getStartDate()) &&
                                 !e.getExpenseDate().isAfter(request.getEndDate()))
                    .collect(Collectors.toList());
        }

        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            try {
                Expense.ExpenseStatus status = Expense.ExpenseStatus.valueOf(request.getStatus().toUpperCase());
                expenses = expenses.stream()
                        .filter(e -> e.getStatus() == status)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status: " + request.getStatus());
            }
        }

        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            expenses = expenses.stream()
                    .filter(e -> e.getCategory().equalsIgnoreCase(request.getCategory()))
                    .collect(Collectors.toList());
        }

        if (request.getEmployeeId() != null && !request.getEmployeeId().isEmpty()) {
            expenses = expenses.stream()
                    .filter(e -> e.getEmployee().getEmployeeId().equals(request.getEmployeeId()))
                    .collect(Collectors.toList());
        }

        if (request.getManagerId() != null && !request.getManagerId().isEmpty()) {
            expenses = expenses.stream()
                    .filter(e -> e.getManager().getEmployeeId().equals(request.getManagerId()))
                    .collect(Collectors.toList());
        }

        return expenses;
    }

    @Transactional(readOnly = true)
    public List<CategoryReportResponse> getCategoryReport() {
        List<Expense> allExpenses = expenseRepository.findAll();
        
        Map<String, List<Expense>> groupedByCategory = allExpenses.stream()
                .collect(Collectors.groupingBy(Expense::getCategory));

        List<CategoryReportResponse> report = new ArrayList<>();

        for (Map.Entry<String, List<Expense>> entry : groupedByCategory.entrySet()) {
            String category = entry.getKey();
            List<Expense> expenses = entry.getValue();

            CategoryReportResponse categoryReport = new CategoryReportResponse();
            categoryReport.setCategory(category);
            categoryReport.setTotalCount((long) expenses.size());

            BigDecimal totalAmount = expenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            categoryReport.setTotalAmount(totalAmount);

            categoryReport.setSubmittedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.SUBMITTED).count()
            );
            categoryReport.setApprovedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.APPROVED).count()
            );
            categoryReport.setRejectedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.REJECTED).count()
            );
            categoryReport.setPaidCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.PAID).count()
            );

            BigDecimal avgAmount = expenses.isEmpty() ? BigDecimal.ZERO : 
                totalAmount.divide(new BigDecimal(expenses.size()), 2, RoundingMode.HALF_UP);
            categoryReport.setAverageAmount(avgAmount);

            report.add(categoryReport);
        }

        return report.stream()
                .sorted(Comparator.comparing(CategoryReportResponse::getTotalAmount).reversed())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeReportResponse> getEmployeeReport() {
        List<User> employees = userRepository.findByRoleRoleName("EMPLOYEE");
        List<EmployeeReportResponse> report = new ArrayList<>();

        for (User employee : employees) {
            List<Expense> expenses = expenseRepository.findByEmployeeId(employee.getId());

            if (expenses.isEmpty()) continue;

            EmployeeReportResponse employeeReport = new EmployeeReportResponse();
            employeeReport.setEmployeeId(employee.getEmployeeId());
            employeeReport.setEmployeeName(employee.getFullName());
            employeeReport.setEmployeeEmail(employee.getEmail());
            employeeReport.setTotalExpenses((long) expenses.size());

            BigDecimal totalAmount = expenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            employeeReport.setTotalAmount(totalAmount);

            employeeReport.setSubmittedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.SUBMITTED).count()
            );
            employeeReport.setApprovedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.APPROVED).count()
            );
            employeeReport.setRejectedCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.REJECTED).count()
            );
            employeeReport.setPaidCount(
                expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.PAID).count()
            );

            List<Expense> paidExpenses = expenses.stream()
                    .filter(e -> e.getStatus() == Expense.ExpenseStatus.PAID)
                    .collect(Collectors.toList());
            BigDecimal totalPaid = paidExpenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            employeeReport.setTotalPaidAmount(totalPaid);

            report.add(employeeReport);
        }

        return report.stream()
                .sorted(Comparator.comparing(EmployeeReportResponse::getTotalAmount).reversed())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ManagerReportResponse> getManagerReport() {
        List<User> managers = userRepository.findByRoleRoleName("MANAGER");
        List<ManagerReportResponse> report = new ArrayList<>();

        for (User manager : managers) {
            List<Expense> expenses = expenseRepository.findByManagerId(manager.getId());

            if (expenses.isEmpty()) continue;

            ManagerReportResponse managerReport = new ManagerReportResponse();
            managerReport.setManagerId(manager.getEmployeeId());
            managerReport.setManagerName(manager.getFullName());
            managerReport.setManagerEmail(manager.getEmail());

            List<Approval> approvals = approvalRepository.findByManagerId(manager.getId());
            managerReport.setTotalExpensesReviewed((long) approvals.size());

            long approvedCount = approvals.stream()
                    .filter(a -> a.getApprovalStatus() == Approval.ApprovalStatus.APPROVED)
                    .count();
            managerReport.setApprovedCount(approvedCount);

            long rejectedCount = approvals.stream()
                    .filter(a -> a.getApprovalStatus() == Approval.ApprovalStatus.REJECTED)
                    .count();
            managerReport.setRejectedCount(rejectedCount);

            BigDecimal approvedAmount = approvals.stream()
                    .filter(a -> a.getApprovalStatus() == Approval.ApprovalStatus.APPROVED)
                    .map(a -> a.getExpense().getAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            managerReport.setTotalApprovedAmount(approvedAmount);

            BigDecimal rejectedAmount = approvals.stream()
                    .filter(a -> a.getApprovalStatus() == Approval.ApprovalStatus.REJECTED)
                    .map(a -> a.getExpense().getAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            managerReport.setTotalRejectedAmount(rejectedAmount);

            double approvalRate = approvals.isEmpty() ? 0.0 :
                    (approvedCount * 100.0) / approvals.size();
            managerReport.setApprovalRate(Math.round(approvalRate * 100.0) / 100.0);

            report.add(managerReport);
        }

        return report.stream()
                .sorted(Comparator.comparing(ManagerReportResponse::getTotalExpensesReviewed).reversed())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DateRangeReportResponse getDateRangeReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BadRequestException("Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        List<Expense> expenses = expenseRepository.findAll().stream()
                .filter(e -> !e.getExpenseDate().isBefore(startDate) && 
                             !e.getExpenseDate().isAfter(endDate))
                .collect(Collectors.toList());

        DateRangeReportResponse report = new DateRangeReportResponse();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalExpenses((long) expenses.size());

        BigDecimal totalAmount = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalAmount(totalAmount);

        report.setSubmittedCount(
            expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.SUBMITTED).count()
        );
        report.setApprovedCount(
            expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.APPROVED).count()
        );
        report.setRejectedCount(
            expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.REJECTED).count()
        );
        report.setPaidCount(
            expenses.stream().filter(e -> e.getStatus() == Expense.ExpenseStatus.PAID).count()
        );

        BigDecimal totalPaid = expenses.stream()
                .filter(e -> e.getStatus() == Expense.ExpenseStatus.PAID)
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalPaidAmount(totalPaid);

        return report;
    }
}