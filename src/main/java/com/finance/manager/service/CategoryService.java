package com.finance.manager.service;

import com.finance.manager.model.*;
import com.finance.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringPaymentRepository recurringPaymentRepository;

    public CategoryService(CategoryRepository categoryRepository, TransactionRepository transactionRepository, BudgetRepository budgetRepository, RecurringPaymentRepository recurringPaymentRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.recurringPaymentRepository = recurringPaymentRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @Transactional
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(Long id, Category updated) {
        Category category = getCategory(id);
        category.setName(updated.getName());
        category.setType(updated.getType());
        category.setDescription(updated.getDescription());
        category.setColor(updated.getColor());
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        List<Transaction> transactions = transactionRepository.findByCategoryId(id);
        for (Transaction t : transactions) {
            t.setCategory(null);
            transactionRepository.save(t);
        }
        categoryRepository.deleteById(id);
    }
}
