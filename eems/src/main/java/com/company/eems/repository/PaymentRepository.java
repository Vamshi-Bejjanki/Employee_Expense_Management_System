package com.company.eems.repository;

import com.company.eems.entity.Payment;
import com.company.eems.entity.Payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByExpenseId(Long expenseId);
    
    List<Payment> findByProcessedById(Long processedById);
    
    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);
    
    boolean existsByExpenseId(Long expenseId);
    
    @Query("SELECT SUM(p.paidAmount) FROM Payment p WHERE p.paymentStatus = :status")
    BigDecimal getTotalPaidAmountByStatus(@Param("status") PaymentStatus status);
    
    List<Payment> findByExpenseEmployeeId(Long employeeId);
}