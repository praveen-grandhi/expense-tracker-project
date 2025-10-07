package com.example.expensetracker.controller;

import com.example.expensetracker.entity.Account;
import com.example.expensetracker.repository.AccountRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountRepository repo;
    public AccountController(AccountRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Account> all() { return repo.findAll(); }

    @PostMapping
    public Account create(@RequestBody Account a) { return repo.save(a); }

    @PutMapping("/{id}")
    public ResponseEntity<Account> update(@PathVariable Long id, @RequestBody Account a) {
        return repo.findById(id).map(existing -> {
            existing.setName(a.getName());
            existing.setBalance(a.getBalance());
            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) { repo.deleteById(id); return ResponseEntity.noContent().build(); }
}
