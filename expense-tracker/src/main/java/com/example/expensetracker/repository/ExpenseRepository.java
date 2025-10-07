package com.example.expensetracker.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.expensetracker.entity.Expense;
import java.time.LocalDateTime;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByAccountId(Long accountId);
    List<Expense> findByCategoryId(Long categoryId);
    List<Expense> findByDateTimeBetween(LocalDateTime start, LocalDateTime end);
}
