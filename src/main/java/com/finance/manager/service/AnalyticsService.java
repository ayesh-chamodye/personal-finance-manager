package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final AccountRepository accountRepository;

    public AnalyticsService(TransactionRepository transactionRepository, BudgetRepository budgetRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAnalytics(LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByDateBetween(startDate, endDate);
        List<Transaction> expenses = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .toList();

        BigDecimal totalExpenses = expenses.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal highestExpense = expenses.stream()
                .map(Transaction::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal lowestExpense = expenses.stream()
                .map(Transaction::getAmount)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? totalIncome.subtract(totalExpenses).multiply(BigDecimal.valueOf(100)).divide(totalIncome, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Map<Category, BigDecimal> categoryExpenses = expenses.stream()
                .filter(t -> t.getCategory() != null)
                .collect(Collectors.groupingBy(Transaction::getCategory, Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        Map.Entry<Category, BigDecimal> topCategory = categoryExpenses.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        BigDecimal topCategoryPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0 && topCategory != null
                ? topCategory.getValue().multiply(BigDecimal.valueOf(100)).divide(totalExpenses, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        int monthsBetween = (int) ((endDate.getYear() - startDate.getYear()) * 12L + (endDate.getMonthValue() - startDate.getMonthValue()));
        BigDecimal averageMonthlySpending = monthsBetween > 0 ? totalExpenses.divide(BigDecimal.valueOf(monthsBetween), 2, RoundingMode.HALF_UP) : totalExpenses;

        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("averageMonthlySpending", averageMonthlySpending);
        analytics.put("highestExpense", highestExpense);
        analytics.put("lowestExpense", lowestExpense);
        analytics.put("savingsRate", savingsRate);
        analytics.put("topCategoryPercentage", topCategoryPercentage);
        analytics.put("topCategoryName", topCategory != null ? topCategory.getKey().getName() : "N/A");
        analytics.put("totalTransactionsCount", (long) transactions.size());
        analytics.put("categoryBreakdown", categoryExpenses);
        return analytics;
    }
}
