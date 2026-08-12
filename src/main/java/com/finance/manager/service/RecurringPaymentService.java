package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RecurringPaymentService {
    private final RecurringPaymentRepository recurringPaymentRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final AccountService accountService;

    public RecurringPaymentService() {
        this.recurringPaymentRepository = new RecurringPaymentRepository();
        this.transactionRepository = new TransactionRepository();
        this.categoryRepository = new CategoryRepository();
        this.accountService = new AccountService();
    }

    public List<RecurringPayment> getAllPayments() {
        return recurringPaymentRepository.findAll();
    }

    public RecurringPayment getPayment(Long id) {
        return recurringPaymentRepository.findById(id).orElseThrow(() -> new RuntimeException("Recurring payment not found"));
    }

    public RecurringPayment createPayment(RecurringPayment payment) {
        Category category = categoryRepository.findById(payment.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        payment.setCategory(category);
        return recurringPaymentRepository.save(payment);
    }

    public void processDuePayments() {
        List<RecurringPayment> due = recurringPaymentRepository.findByStatusAndNextDueDateLessThanEqual("ACTIVE", LocalDate.now());
        for (RecurringPayment payment : due) {
            Transaction transaction = new Transaction();
            transaction.setDescription("Recurring: " + payment.getName());
            transaction.setAmount(payment.getAmount());
            transaction.setType(payment.getType());
            transaction.setDate(LocalDate.now());
            transaction.setCategory(payment.getCategory());
            accountService.addTransaction(transaction);
            payment.setNextDueDate(calculateNextDue(payment));
            recurringPaymentRepository.save(payment);
        }
    }

    private LocalDate calculateNextDue(RecurringPayment payment) {
        return switch (payment.getFrequency()) {
            case "DAILY" -> payment.getNextDueDate().plusDays(1);
            case "WEEKLY" -> payment.getNextDueDate().plusWeeks(1);
            case "QUARTERLY" -> payment.getNextDueDate().plusMonths(3);
            default -> payment.getNextDueDate().plusMonths(1);
        };
    }
}
