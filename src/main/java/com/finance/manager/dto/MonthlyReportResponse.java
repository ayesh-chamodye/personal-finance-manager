package com.finance.manager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyReportResponse(
    LocalDate month,
    BigDecimal totalIncome,
    BigDecimal totalExpenses,
    BigDecimal netSavings,
    BigDecimal budgetUtilization,
    BigDecimal topCategoryExpense,
    String topCategoryName
) {}
