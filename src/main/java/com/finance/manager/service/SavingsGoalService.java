package com.finance.manager.service;

import com.finance.manager.model.SavingsGoal;
import com.finance.manager.model.Transaction;
import com.finance.manager.repository.SavingsGoalRepository;
import com.finance.manager.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SavingsGoalService {
    private final SavingsGoalRepository savingsGoalRepository;
    private final TransactionRepository transactionRepository;

    public SavingsGoalService(SavingsGoalRepository savingsGoalRepository, TransactionRepository transactionRepository) {
        this.savingsGoalRepository = savingsGoalRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<SavingsGoal> getAllGoals() {
        return savingsGoalRepository.findAll();
    }

    public SavingsGoal getGoal(Long id) {
        return savingsGoalRepository.findById(id).orElseThrow(() -> new RuntimeException("Savings goal not found"));
    }

    @Transactional
    public SavingsGoal createGoal(SavingsGoal goal) {
        goal.setCurrentAmount(BigDecimal.ZERO);
        return savingsGoalRepository.save(goal);
    }

    @Transactional
    public SavingsGoal updateProgress(Long id) {
        SavingsGoal goal = getGoal(id);
        BigDecimal contributions = transactionRepository.findAll().stream()
                .filter(t -> "INCOME".equals(t.getType()) && t.getCategory() != null && "Savings".equalsIgnoreCase(t.getCategory().getName()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        goal.setCurrentAmount(contributions);
        return savingsGoalRepository.save(goal);
    }

    @Transactional
    public SavingsGoal updateGoal(Long id, SavingsGoal updated) {
        SavingsGoal goal = getGoal(id);
        goal.setName(updated.getName());
        goal.setDescription(updated.getDescription());
        goal.setTargetAmount(updated.getTargetAmount());
        goal.setTargetDate(updated.getTargetDate());
        goal.setStatus(updated.getStatus());
        return savingsGoalRepository.save(goal);
    }

    @Transactional
    public void deleteGoal(Long id) {
        savingsGoalRepository.deleteById(id);
    }
}
