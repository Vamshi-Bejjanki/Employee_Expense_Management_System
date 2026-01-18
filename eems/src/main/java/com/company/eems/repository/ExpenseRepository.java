package com.company.eems.repository;

import com.company.eems.entity.Expense;
import com.company.eems.entity.Expense.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    List<Expense> findByEmployeeId(Long employeeId);
    
    List<Expense> findByManagerId(Long managerId);
    
    List<Expense> findByStatus(ExpenseStatus status);
    
    List<Expense> findByEmployeeIdAndStatus(Long employeeId, ExpenseStatus status);
    
    List<Expense> findByManagerIdAndStatus(Long managerId, ExpenseStatus status);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.status = :status")
    BigDecimal getTotalAmountByStatus(@Param("status") ExpenseStatus status);
    
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.status = :status GROUP BY e.category")
    List<Object[]> getCategoryWiseExpenseByStatus(@Param("status") ExpenseStatus status);
    
    List<Expense> findByCategory(String category);
}