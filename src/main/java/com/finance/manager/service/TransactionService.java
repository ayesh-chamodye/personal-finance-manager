package com.finance.manager.service;

import com.finance.manager.model.Account;
import com.finance.manager.model.Transaction;
import com.finance.manager.repository.AccountRepository;
import com.finance.manager.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.accountService = accountService;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> searchTransactions(String type, Long categoryId, Long accountId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findAll();
        return transactions.stream()
                .filter(t -> type == null || type.isEmpty() || type.equals(t.getType()))
                .filter(t -> categoryId == null || (t.getCategory() != null && categoryId.equals(t.getCategory().getId())))
                .filter(t -> accountId == null || (t.getAccount() != null && accountId.equals(t.getAccount().getId())))
                .filter(t -> startDate == null || (t.getDate() != null && !t.getDate().isBefore(startDate)))
                .filter(t -> endDate == null || (t.getDate() != null && !t.getDate().isAfter(endDate)))
                .toList();
    }

    public Transaction getTransaction(Long id) {
        return transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        Account account = transaction.getAccount();
        if (account == null || account.getId() == null) {
            throw new RuntimeException("Account is required");
        }
        return accountService.addTransaction(transaction);
    }

    @Transactional
    public Transaction updateTransaction(Long id, Transaction updated) {
        Transaction transaction = getTransaction(id);
        Account oldAccount = transaction.getAccount();
        BigDecimal oldAmount = transaction.getAmount();

        transaction.setDescription(updated.getDescription());
        transaction.setAmount(updated.getAmount());
        transaction.setType(updated.getType());
        transaction.setDate(updated.getDate());
        transaction.setNotes(updated.getNotes());
        transaction.setStatus(updated.getStatus());

        if (oldAccount != null && oldAccount.getId() != null) {
            if ("INCOME".equals(transaction.getType())) {
                oldAccount.setBalance(oldAccount.getBalance().subtract(oldAmount));
            } else {
                oldAccount.setBalance(oldAccount.getBalance().add(oldAmount));
            }
            accountRepository.save(oldAccount);
        }

        Account newAccount = updated.getAccount();
        if (newAccount != null && newAccount.getId() != null) {
            newAccount = accountRepository.findById(newAccount.getId()).orElseThrow(() -> new RuntimeException("Account not found"));
            transaction.setAccount(newAccount);
            if ("INCOME".equals(transaction.getType())) {
                newAccount.setBalance(newAccount.getBalance().add(updated.getAmount()));
            } else {
                newAccount.setBalance(newAccount.getBalance().subtract(updated.getAmount()));
            }
            accountRepository.save(newAccount);
        }

        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = getTransaction(id);
        Account account = transaction.getAccount();
        if (account != null && account.getId() != null) {
            if ("INCOME".equals(transaction.getType())) {
                account.setBalance(account.getBalance().subtract(transaction.getAmount()));
            } else {
                account.setBalance(account.getBalance().add(transaction.getAmount()));
            }
            accountRepository.save(account);
        }
        transactionRepository.deleteById(id);
    }
}
