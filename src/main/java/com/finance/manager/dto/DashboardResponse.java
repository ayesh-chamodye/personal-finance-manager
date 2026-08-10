package com.finance.manager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DashboardResponse(
    BigDecimal totalBalance,
    BigDecimal monthlyIncome,
    BigDecimal monthlyExpenses,
    BigDecimal netSavings,
    BigDecimal budgetUtilization,
    Long totalTransactions,
    Long activeBudgets,
    Long savingsGoals
) {}
