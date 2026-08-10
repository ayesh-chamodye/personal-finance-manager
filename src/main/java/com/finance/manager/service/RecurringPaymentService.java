package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.RecurringPaymentRepository;
import com.finance.manager.repository.TransactionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RecurringPaymentService {
    private final RecurringPaymentRepository recurringPaymentRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final AccountService accountService;

    public RecurringPaymentService(RecurringPaymentRepository recurringPaymentRepository, TransactionRepository transactionRepository, CategoryRepository categoryRepository, AccountService accountService) {
        this.recurringPaymentRepository = recurringPaymentRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.accountService = accountService;
    }

    public List<RecurringPayment> getAllPayments() {
        return recurringPaymentRepository.findAll();
    }

    public RecurringPayment getPayment(Long id) {
        return recurringPaymentRepository.findById(id).orElseThrow(() -> new RuntimeException("Recurring payment not found"));
    }

    @Transactional
    public RecurringPayment createPayment(RecurringPayment payment) {
        Category category = categoryRepository.findById(payment.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        payment.setCategory(category);
        return recurringPaymentRepository.save(payment);
    }

    @Transactional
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

    @Scheduled(cron = "0 0 6 * * ?")
    public void scheduledProcess() {
        processDuePayments();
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
