package com.company.eems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String employeeId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String upiId;
    private String role;
    private Boolean isActive;
}