package com.example.expensetracker.controller;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.repository.ExpenseRepository;
import com.example.expensetracker.service.ExpenseService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;
    private final ExpenseRepository repo;

    public ExpenseController(ExpenseService service, ExpenseRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @GetMapping
    public List<Expense> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Expense> get(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Expense create(@RequestBody Expense e) {
        return service.createExpense(e);
    }

    @PutMapping("/{id}")
    public Expense update(@PathVariable Long id, @RequestBody Expense e) {
        return service.updateExpense(id, e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.deleteExpense(id); }

    // simple report: sum by category
    @GetMapping("/report/sum-by-category")
    public Map<String, BigDecimal> sumByCategory(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return service.sumByCategory(java.util.Optional.ofNullable(from), java.util.Optional.ofNullable(to));
    }

    // export CSV for all expenses
    @GetMapping("/export/csv")
    public ResponseEntity<String> exportCsv() throws Exception {
        List<Expense> list = repo.findAll();
        StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT.withHeader("id","amount","description","datetime","category","account"))) {
            for (Expense e : list) {
                printer.printRecord(
                        e.getId(),
                        e.getAmount(),
                        e.getDescription(),
                        e.getDateTime(),
                        e.getCategory()!=null?e.getCategory().getName():"",
                        e.getAccount()!=null?e.getAccount().getName():""
                );
            }
        }
        String csv = out.toString();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses.csv");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.TEXT_PLAIN).body(csv);
    }
}
