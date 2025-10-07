package com.example.expensetracker.controller;

import com.example.expensetracker.entity.RecurringExpense;
import com.example.expensetracker.repository.RecurringExpenseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring")
public class RecurringController {
    private final RecurringExpenseRepository repo;
    public RecurringController(RecurringExpenseRepository repo) { this.repo = repo; }

    @GetMapping
    public List<RecurringExpense> all() { return repo.findAll(); }

    @PostMapping
    public RecurringExpense create(@RequestBody RecurringExpense r) { return repo.save(r); }

    @PutMapping("/{id}")
    public RecurringExpense update(@PathVariable Long id, @RequestBody RecurringExpense r) {
        return repo.findById(id).map(existing -> {
            existing.setName(r.getName());
            existing.setAmount(r.getAmount());
            existing.setCategory(r.getCategory());
            existing.setAccount(r.getAccount());
            existing.setFrequency(r.getFrequency());
            existing.setNextRunDate(r.getNextRunDate());
            return repo.save(existing);
        }).orElseThrow();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { repo.deleteById(id); }
}
