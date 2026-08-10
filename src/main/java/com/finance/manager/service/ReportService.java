package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final AccountRepository accountRepository;

    public ReportService(TransactionRepository transactionRepository, BudgetRepository budgetRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getMonthlyReport(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> transactions = transactionRepository.findByDateBetween(startDate, endDate);
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netSavings = totalIncome.subtract(totalExpenses);

        Map<Category, BigDecimal> categoryExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()) && t.getCategory() != null)
                .collect(Collectors.groupingBy(Transaction::getCategory, Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        Map.Entry<Category, BigDecimal> topCategory = categoryExpenses.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        List<Budget> monthBudgets = budgetRepository.findAll().stream()
                .filter(b -> !b.getStartDate().isAfter(startDate) && !b.getEndDate().isBefore(endDate))
                .toList();
        BigDecimal totalBudget = monthBudgets.stream()
                .map(Budget::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetUtilization = totalBudget.compareTo(BigDecimal.ZERO) > 0
                ? totalExpenses.multiply(BigDecimal.valueOf(100)).divide(totalBudget, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("year", year);
        report.put("month", month);
        report.put("totalIncome", totalIncome);
        report.put("totalExpenses", totalExpenses);
        report.put("netSavings", netSavings);
        report.put("budgetUtilization", budgetUtilization);
        report.put("topCategoryName", topCategory != null ? topCategory.getKey().getName() : "N/A");
        report.put("topCategoryExpense", topCategory != null ? topCategory.getValue() : BigDecimal.ZERO);
        report.put("categoryBreakdown", categoryExpenses);
        report.put("transactions", transactions);
        return report;
    }
}
