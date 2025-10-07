package com.example.expensetracker.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.expensetracker.entity.RecurringExpense;
import java.time.LocalDate;
import java.util.List;

public interface RecurringExpenseRepository extends JpaRepository<RecurringExpense, Long> {
    List<RecurringExpense> findByNextRunDateLessThanEqual(LocalDate date);
}
