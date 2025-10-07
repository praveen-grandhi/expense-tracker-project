package com.example.expensetracker.service;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.entity.RecurringExpense;
import com.example.expensetracker.repository.RecurringExpenseRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecurringService {

    private final RecurringExpenseRepository recurringRepo;
    private final ExpenseService expenseService;

    public RecurringService(RecurringExpenseRepository recurringRepo, ExpenseService expenseService) {
        this.recurringRepo = recurringRepo;
        this.expenseService = expenseService;
    }

    // runs every day at 00:10
    @Scheduled(cron = "0 10 0 * * *")
    @Transactional
    public void runRecurring() {
        LocalDate today = LocalDate.now();
        List<RecurringExpense> due = recurringRepo.findByNextRunDateLessThanEqual(today);
        for (RecurringExpense r : due) {
            Expense e = new Expense();
            e.setAmount(r.getAmount());
            e.setDescription("Recurring: " + r.getName());
            e.setCategory(r.getCategory());
            e.setAccount(r.getAccount());
            e.setDateTime(LocalDateTime.now());
            expenseService.createExpense(e);

            // advance nextRunDate
            LocalDate next = switch (r.getFrequency().toUpperCase()) {
                case "DAILY" -> r.getNextRunDate().plusDays(1);
                case "WEEKLY" -> r.getNextRunDate().plusWeeks(1);
                case "MONTHLY" -> r.getNextRunDate().plusMonths(1);
                default -> r.getNextRunDate().plusMonths(1);
            };
            r.setNextRunDate(next);
            recurringRepo.save(r);
        }
    }
}
