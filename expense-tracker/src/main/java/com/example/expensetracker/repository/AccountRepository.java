package com.example.expensetracker.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.expensetracker.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
