package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final BudgetRepository budgetRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final RecurringPaymentRepository recurringPaymentRepository;

    public DashboardService(TransactionRepository transactionRepository, AccountRepository accountRepository,
                            BudgetRepository budgetRepository, SavingsGoalRepository savingsGoalRepository,
                            RecurringPaymentRepository recurringPaymentRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.budgetRepository = budgetRepository;
        this.savingsGoalRepository = savingsGoalRepository;
        this.recurringPaymentRepository = recurringPaymentRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardData() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        List<Account> accounts = accountRepository.findAll();
        BigDecimal totalBalance = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Transaction> monthTransactions = transactionRepository.findByDateBetween(monthStart, monthEnd);
        BigDecimal monthlyIncome = monthTransactions.stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal monthlyExpenses = monthTransactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netSavings = monthlyIncome.subtract(monthlyExpenses);

        List<Budget> activeBudgets = budgetRepository.findAll().stream()
                .filter(b -> "ACTIVE".equals(b.getStatus()))
                .toList();
        BigDecimal totalBudget = activeBudgets.stream()
                .map(Budget::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalSpent = activeBudgets.stream()
                .map(Budget::getSpent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetUtilization = totalBudget.compareTo(BigDecimal.ZERO) > 0
                ? totalSpent.multiply(BigDecimal.valueOf(100)).divide(totalBudget, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        long activeSavingsGoals = savingsGoalRepository.findAll().stream()
                .filter(g -> "ACTIVE".equals(g.getStatus()))
                .count();

        Map<String, Object> data = new HashMap<>();
        data.put("totalBalance", totalBalance);
        data.put("monthlyIncome", monthlyIncome);
        data.put("monthlyExpenses", monthlyExpenses);
        data.put("netSavings", netSavings);
        data.put("budgetUtilization", budgetUtilization);
        data.put("totalTransactions", (long) monthTransactions.size());
        data.put("activeBudgets", (long) activeBudgets.size());
        data.put("savingsGoals", activeSavingsGoals);
        data.put("accounts", accounts);
        data.put("recentTransactions", monthTransactions.stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).limit(10).toList());
        return data;
    }
}
