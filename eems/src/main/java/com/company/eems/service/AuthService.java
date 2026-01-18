package com.company.eems.service;

import com.company.eems.config.CustomUserDetailsService;
import com.company.eems.config.JwtUtil;
import com.company.eems.dto.LoginRequest;
import com.company.eems.dto.LoginResponse;
import com.company.eems.dto.SignupRequest;
import com.company.eems.dto.UserResponse;
import com.company.eems.entity.User;
import com.company.eems.exception.BadRequestException;
import com.company.eems.exception.ResourceNotFoundException;
import com.company.eems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public UserResponse signup(SignupRequest request) {
        // Step 1: Check if user exists in database (added by admin)
        User user = userRepository.findByEmployeeId(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found. Please contact admin to add you to the system first."
                ));

        // Step 2: Verify the name matches what admin entered
        if (!user.getFullName().equalsIgnoreCase(request.getFullName().trim())) {
            throw new BadRequestException("Name does not match admin records. Please use the exact name provided by admin.");
        }

        // Step 3: Check if user has already signed up
        if (user.getHasSignedUp()) {
            throw new BadRequestException("You have already completed signup. Please login instead.");
        }

        // Step 4: Check if user is active
        if (!user.getIsActive()) {
            throw new BadRequestException("Your account is inactive. Please contact admin.");
        }

        // Step 5: Set password and UPI ID (if employee)
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Only employees need UPI ID
        if (user.getRole().getRoleName().equals("EMPLOYEE")) {
            if (request.getUpiId() == null || request.getUpiId().trim().isEmpty()) {
                throw new BadRequestException("UPI ID is required for employees");
            }
            user.setUpiId(request.getUpiId().trim());
        }

        user.setHasSignedUp(true);
        
        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // Step 1: Authenticate using Spring Security
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmployeeId(), request.getPassword())
        );

        // Step 2: Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmployeeId());
        User user = userDetailsService.getUserByEmployeeId(request.getEmployeeId());

        // Step 3: Generate JWT token
        String token = jwtUtil.generateToken(userDetails, user.getRole().getRoleName());

        // Step 4: Return response
        UserResponse userResponse = mapToUserResponse(user);
        return new LoginResponse(token, userResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String employeeId) {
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
}