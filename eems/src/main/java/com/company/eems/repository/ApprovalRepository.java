package com.company.eems.repository;

import com.company.eems.entity.Approval;
import com.company.eems.entity.Approval.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    
    Optional<Approval> findByExpenseId(Long expenseId);
    
    List<Approval> findByManagerId(Long managerId);
    
    List<Approval> findByApprovalStatus(ApprovalStatus approvalStatus);
    
    List<Approval> findByManagerIdAndApprovalStatus(Long managerId, ApprovalStatus approvalStatus);
    
    boolean existsByExpenseId(Long expenseId);
}