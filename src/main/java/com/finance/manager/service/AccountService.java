package com.finance.manager.service;

import com.finance.manager.model.Account;
import com.finance.manager.model.Transaction;
import com.finance.manager.repository.AccountRepository;
import com.finance.manager.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Account createAccount(Account account) {
        account.setBalance(account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO);
        return accountRepository.save(account);
    }

    @Transactional
    public Account updateBalance(Long accountId, BigDecimal amount, String type) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if ("INCOME".equals(type)) {
            account.setBalance(account.getBalance().add(amount));
        } else {
            account.setBalance(account.getBalance().subtract(amount));
        }
        return accountRepository.save(account);
    }

    @Transactional
    public Transaction addTransaction(Transaction transaction) {
        Account account = transaction.getAccount();
        if (account == null || account.getId() == null) {
            throw new RuntimeException("Account is required");
        }
        account = accountRepository.findById(account.getId())
                .orElseThrow(() -> new RuntimeException("Account not found"));
        transaction.setAccount(account);

        if ("INCOME".equals(transaction.getType())) {
            account.setBalance(account.getBalance().add(transaction.getAmount()));
        } else {
            account.setBalance(account.getBalance().subtract(transaction.getAmount()));
        }
        accountRepository.save(account);
        return transactionRepository.save(transaction);
    }

    public BigDecimal getTotalBalance() {
        return accountRepository.findAll().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
}
