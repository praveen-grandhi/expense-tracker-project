package com.example.expensetracker.service;

import com.example.expensetracker.entity.*;
import com.example.expensetracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepo;
    private final AccountRepository accountRepo;
    private final CategoryRepository categoryRepo;

    public ExpenseService(ExpenseRepository expenseRepo, AccountRepository accountRepo, CategoryRepository categoryRepo) {
        this.expenseRepo = expenseRepo;
        this.accountRepo = accountRepo;
        this.categoryRepo = categoryRepo;
    }

    @Transactional
    public Expense createExpense(Expense e) {
        // update account balance (simple subtract)
        if (e.getAccount() != null && e.getAccount().getId() != null) {
            Account acc = accountRepo.findById(e.getAccount().getId())
                    .orElseThrow(() -> new NoSuchElementException("Account not found"));
            acc.setBalance(acc.getBalance().subtract(e.getAmount() == null ? BigDecimal.ZERO : e.getAmount()));
            accountRepo.save(acc);
            e.setAccount(acc);
        }
        if (e.getCategory() != null && e.getCategory().getId() != null) {
            Category c = categoryRepo.findById(e.getCategory().getId()).orElse(null);
            e.setCategory(c);
        }
        e.setDateTime(LocalDateTime.now());
        return expenseRepo.save(e);
    }

    public Expense updateExpense(Long id, Expense updated) {
        Expense ex = expenseRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Expense not found"));
        ex.setAmount(updated.getAmount());
        ex.setDescription(updated.getDescription());
        ex.setDateTime(updated.getDateTime() == null ? ex.getDateTime() : updated.getDateTime());
        ex.setCategory(updated.getCategory());
        ex.setAccount(updated.getAccount());
        return expenseRepo.save(ex);
    }

    public void deleteExpense(Long id) {
        expenseRepo.deleteById(id);
    }

    public List<Expense> getAll() { return expenseRepo.findAll(); }
    public Optional<Expense> getById(Long id) { return expenseRepo.findById(id); }
    public List<Expense> getByAccount(Long accountId) { return expenseRepo.findByAccountId(accountId); }
    public List<Expense> getByCategory(Long categoryId) { return expenseRepo.findByCategoryId(categoryId); }

    // simple report: sum by category
    public Map<String, BigDecimal> sumByCategory(Optional<LocalDateTime> from, Optional<LocalDateTime> to) {
        LocalDateTime s = from.orElse(LocalDateTime.of(1970,1,1,0,0));
        LocalDateTime e = to.orElse(LocalDateTime.now());
        List<Expense> list = expenseRepo.findByDateTimeBetween(s, e);
        Map<String, BigDecimal> map = new HashMap<>();
        for (Expense ex : list) {
            String cat = ex.getCategory() != null ? ex.getCategory().getName() : "Uncategorized";
            map.put(cat, map.getOrDefault(cat, BigDecimal.ZERO).add(ex.getAmount() == null ? BigDecimal.ZERO : ex.getAmount()));
        }
        return map;
    }
}
