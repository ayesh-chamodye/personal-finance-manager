package com.finance.manager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnalyticsResponse(
    BigDecimal averageMonthlySpending,
    BigDecimal highestExpense,
    BigDecimal lowestExpense,
    BigDecimal savingsRate,
    BigDecimal topCategoryPercentage,
    String topCategoryName,
    Long totalTransactionsCount
) {}
