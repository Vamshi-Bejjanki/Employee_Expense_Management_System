package com.company.eems.service;

import com.company.eems.dto.*;
import com.company.eems.entity.Expense;
import com.company.eems.entity.Role;
import com.company.eems.entity.User;
import com.company.eems.exception.BadRequestException;
import com.company.eems.exception.ResourceNotFoundException;
import com.company.eems.repository.ExpenseRepository;
import com.company.eems.repository.RoleRepository;
import com.company.eems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Transactional
    public UserResponse addUser(AddUserRequest request) {
        // Step 1: Validate employee ID doesn't already exist
        if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BadRequestException("Employee ID '" + request.getEmployeeId() + "' already exists");
        }

        // Step 2: Validate email doesn't already exist
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' already exists");
        }

        // Step 3: Get the role
        Role role = roleRepository.findByRoleName(request.getRole())
                .orElseThrow(() -> new ResourceNotFoundException("Role", "roleName", request.getRole()));

        // Step 4: Create user
        User user = new User();
        user.setEmployeeId(request.getEmployeeId());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(role);
        user.setPassword("TEMP_PASSWORD"); // Temporary, will be set during signup
        user.setIsActive(true);
        user.setHasSignedUp(false); // User needs to complete signup

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    @Transactional
    public void removeUser(String employeeId) {
        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));

        // Prevent removing users who have submitted expenses
        List<Expense> userExpenses = expenseRepository.findByEmployeeId(user.getId());
        if (!userExpenses.isEmpty()) {
            throw new BadRequestException(
                "Cannot remove user '" + employeeId + "'. User has " + userExpenses.size() + 
                " expense(s) in the system. Deactivate the user instead."
            );
        }

        userRepository.delete(user);
    }

    @Transactional
    public UserResponse deactivateUser(String employeeId) {
        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));

        if (!user.getIsActive()) {
            throw new BadRequestException("User '" + employeeId + "' is already inactive");
        }

        user.setIsActive(false);
        User updatedUser = userRepository.save(user);

        return mapToUserResponse(updatedUser);
    }

    @Transactional
    public UserResponse activateUser(String employeeId) {
        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));

        if (user.getIsActive()) {
            throw new BadRequestException("User '" + employeeId + "' is already active");
        }

        user.setIsActive(true);
        User updatedUser = userRepository.save(user);

        return mapToUserResponse(updatedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(String roleName) {
        // Validate role exists
        roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "roleName", roleName));

        return userRepository.findByRoleRoleName(roleName).stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getPendingSignups() {
        return userRepository.findByHasSignedUpFalse().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ManagerListResponse> getManagerList() {
        return userRepository.findByRoleRoleName("MANAGER").stream()
                .filter(User::getIsActive)
                .map(this::mapToManagerListResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SystemStatsResponse getSystemStats() {
        SystemStatsResponse stats = new SystemStatsResponse();

        // User Statistics
        SystemStatsResponse.UserStats userStats = new SystemStatsResponse.UserStats();
        userStats.setTotalUsers(userRepository.count());
        userStats.setActiveUsers((long) userRepository.findByIsActiveTrue().size());
        userStats.setPendingSignups((long) userRepository.findByHasSignedUpFalse().size());

        // Users by role
        Map<String, Long> usersByRole = new HashMap<>();
        usersByRole.put("ADMIN", (long) userRepository.findByRoleRoleName("ADMIN").size());
        usersByRole.put("EMPLOYEE", (long) userRepository.findByRoleRoleName("EMPLOYEE").size());
        usersByRole.put("MANAGER", (long) userRepository.findByRoleRoleName("MANAGER").size());
        usersByRole.put("FINANCE", (long) userRepository.findByRoleRoleName("FINANCE").size());
        userStats.setUsersByRole(usersByRole);

        stats.setUserStats(userStats);

        // Expense Statistics
        SystemStatsResponse.ExpenseStats expenseStats = new SystemStatsResponse.ExpenseStats();
        expenseStats.setTotalExpenses(expenseRepository.count());
        expenseStats.setSubmittedExpenses((long) expenseRepository.findByStatus(Expense.ExpenseStatus.SUBMITTED).size());
        expenseStats.setApprovedExpenses((long) expenseRepository.findByStatus(Expense.ExpenseStatus.APPROVED).size());
        expenseStats.setRejectedExpenses((long) expenseRepository.findByStatus(Expense.ExpenseStatus.REJECTED).size());
        expenseStats.setPaidExpenses((long) expenseRepository.findByStatus(Expense.ExpenseStatus.PAID).size());

        BigDecimal totalApproved = expenseRepository.getTotalAmountByStatus(Expense.ExpenseStatus.APPROVED);
        BigDecimal totalPaid = expenseRepository.getTotalAmountByStatus(Expense.ExpenseStatus.PAID);
        expenseStats.setTotalApprovedAmount(totalApproved != null ? totalApproved : BigDecimal.ZERO);
        expenseStats.setTotalPaidAmount(totalPaid != null ? totalPaid : BigDecimal.ZERO);

        stats.setExpenseStats(expenseStats);

        // Category-wise expenses (approved only)
        List<Object[]> categoryData = expenseRepository.getCategoryWiseExpenseByStatus(Expense.ExpenseStatus.APPROVED);
        List<SystemStatsResponse.CategoryExpense> categoryExpenses = categoryData.stream()
                .map(row -> new SystemStatsResponse.CategoryExpense(
                        (String) row[0],
                        (BigDecimal) row[1],
                        0L // Count will be calculated separately if needed
                ))
                .collect(Collectors.toList());
        stats.setCategoryWiseExpenses(categoryExpenses);

        return stats;
    }

    @Transactional(readOnly = true)
    public UserResponse getUserDetails(String employeeId) {
        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));
        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmployeeId(user.getEmployeeId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setUpiId(user.getUpiId());
        response.setRole(user.getRole().getRoleName());
        response.setIsActive(user.getIsActive());
        return response;
    }

    private ManagerListResponse mapToManagerListResponse(User user) {
        ManagerListResponse response = new ManagerListResponse();
        response.setId(user.getId());
        response.setEmployeeId(user.getEmployeeId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setIsActive(user.getIsActive());
        return response;
    }
}