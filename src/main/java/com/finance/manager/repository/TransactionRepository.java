package com.finance.manager.repository;

import com.finance.manager.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountId(Long accountId);
    List<Transaction> findByCategoryId(Long categoryId);
    List<Transaction> findByDateBetween(LocalDate start, LocalDate end);
    List<Transaction> findByType(String type);
}
