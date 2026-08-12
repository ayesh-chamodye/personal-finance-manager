package com.finance.manager.service;

import com.finance.manager.model.Budget;
import com.finance.manager.model.Category;
import com.finance.manager.model.Transaction;
import com.finance.manager.repository.BudgetRepository;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public BudgetService() {
        this.budgetRepository = new BudgetRepository();
        this.transactionRepository = new TransactionRepository();
        this.categoryRepository = new CategoryRepository();
    }

    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    public Budget getBudget(Long id) {
        return budgetRepository.findById(id).orElseThrow(() -> new RuntimeException("Budget not found"));
    }

    public Budget createBudget(Budget budget) {
        Category category = categoryRepository.findById(budget.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        budget.setCategory(category);
        budget.setSpent(BigDecimal.ZERO);
        return budgetRepository.save(budget);
    }

    public Budget updateSpent(Long id) {
        Budget budget = getBudget(id);
        List<Transaction> transactions = transactionRepository.findByDateBetween(budget.getStartDate(), budget.getEndDate());
        BigDecimal spent = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()) && t.getCategory() != null && t.getCategory().getId().equals(budget.getCategory().getId()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        budget.setSpent(spent);
        return budgetRepository.save(budget);
    }

    public Budget updateBudget(Long id, Budget updated) {
        Budget budget = getBudget(id);
        budget.setName(updated.getName());
        budget.setAmount(updated.getAmount());
        budget.setStartDate(updated.getStartDate());
        budget.setEndDate(updated.getEndDate());
        budget.setPeriod(updated.getPeriod());
        budget.setDescription(updated.getDescription());
        budget.setStatus(updated.getStatus());
        return budgetRepository.save(budget);
    }

    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }
}
