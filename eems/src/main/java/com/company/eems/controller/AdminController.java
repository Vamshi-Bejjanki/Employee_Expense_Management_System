package com.company.eems.controller;

import com.company.eems.dto.*;
import com.company.eems.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * Add a new user to the system
     * POST /api/admin/users
     */
    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> addUser(@Valid @RequestBody AddUserRequest request) {
        UserResponse user = adminService.addUser(request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User added successfully. User can now complete signup.");
        response.put("user", user);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get all users in the system
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Get users by role
     * GET /api/admin/users/role/{roleName}
     */
    @GetMapping("/users/role/{roleName}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable String roleName) {
        List<UserResponse> users = adminService.getUsersByRole(roleName.toUpperCase());
        return ResponseEntity.ok(users);
    }

    /**
     * Get user details by employee ID
     * GET /api/admin/users/{employeeId}
     */
    @GetMapping("/users/{employeeId}")
    public ResponseEntity<UserResponse> getUserDetails(@PathVariable String employeeId) {
        UserResponse user = adminService.getUserDetails(employeeId);
        return ResponseEntity.ok(user);
    }

    /**
     * Get users who haven't completed signup
     * GET /api/admin/users/pending-signups
     */
    @GetMapping("/users/pending-signups")
    public ResponseEntity<List<UserResponse>> getPendingSignups() {
        List<UserResponse> users = adminService.getPendingSignups();
        return ResponseEntity.ok(users);
    }

    /**
     * Get list of active managers (for employee use)
     * GET /api/admin/managers
     */
    @GetMapping("/managers")
    public ResponseEntity<List<ManagerListResponse>> getManagerList() {
        List<ManagerListResponse> managers = adminService.getManagerList();
        return ResponseEntity.ok(managers);
    }

    /**
     * Deactivate a user
     * PUT /api/admin/users/{employeeId}/deactivate
     */
    @PutMapping("/users/{employeeId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateUser(@PathVariable String employeeId) {
        UserResponse user = adminService.deactivateUser(employeeId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User deactivated successfully");
        response.put("user", user);

        return ResponseEntity.ok(response);
    }

    /**
     * Activate a user
     * PUT /api/admin/users/{employeeId}/activate
     */
    @PutMapping("/users/{employeeId}/activate")
    public ResponseEntity<Map<String, Object>> activateUser(@PathVariable String employeeId) {
        UserResponse user = adminService.activateUser(employeeId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User activated successfully");
        response.put("user", user);

        return ResponseEntity.ok(response);
    }

    /**
     * Remove a user from the system
     * DELETE /api/admin/users/{employeeId}
     */
    @DeleteMapping("/users/{employeeId}")
    public ResponseEntity<Map<String, String>> removeUser(@PathVariable String employeeId) {
        adminService.removeUser(employeeId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User removed successfully");
        response.put("employeeId", employeeId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get system-level statistics
     * GET /api/admin/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<SystemStatsResponse> getSystemStats() {
        SystemStatsResponse stats = adminService.getSystemStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check for admin module
     * GET /api/admin/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Admin module is running");
        return ResponseEntity.ok(response);
    }
}