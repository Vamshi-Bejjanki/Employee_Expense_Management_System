package com.company.eems.repository;

import com.company.eems.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmployeeId(String employeeId);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmployeeId(String employeeId);
    
    boolean existsByEmail(String email);
    
    List<User> findByRoleRoleName(String roleName);
    
    List<User> findByIsActiveTrue();
    
    List<User> findByHasSignedUpFalse();
}