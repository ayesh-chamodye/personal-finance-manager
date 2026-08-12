package com.finance.manager.ui;

import com.finance.manager.model.Transaction;
import com.finance.manager.model.Account;
import com.finance.manager.model.Category;
import com.finance.manager.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionsPanel extends JPanel {
    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CategoryService categoryService;

    private DefaultTableModel tableModel;
    private JTable transactionsTable;

    public TransactionsPanel(TransactionService transactionService, AccountService accountService, CategoryService categoryService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.categoryService = categoryService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Transaction");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Date", "Description", "Amount", "Type", "Account", "Category"};
        tableModel = new DefaultTableModel(columns, 0);
        transactionsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(transactionsTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<Transaction> transactions = transactionService.getAllTransactions();
            for (Transaction t : transactions) {
                tableModel.addRow(new Object[]{
                        t.getDate(),
                        t.getDescription(),
                        t.getAmount(),
                        t.getType(),
                        t.getAccount() != null ? t.getAccount().getName() : "",
                        t.getCategory() != null ? t.getCategory().getName() : ""
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Transaction", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));

        dialog.add(new JLabel("Description:"));
        JTextField descField = new JTextField();
        dialog.add(descField);

        dialog.add(new JLabel("Amount:"));
        JTextField amountField = new JTextField();
        dialog.add(amountField);

        dialog.add(new JLabel("Type:"));
        String[] types = {"EXPENSE", "INCOME"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        dialog.add(typeCombo);

        dialog.add(new JLabel("Date:"));
        JTextField dateField = new JTextField(LocalDate.now().toString());
        dialog.add(dateField);

        dialog.add(new JLabel("Account:"));
        java.util.List<Account> accounts = accountService.getAllAccounts();
        String[] accountNames = accounts.stream().map(Account::getName).toArray(String[]::new);
        JComboBox<String> accountCombo = new JComboBox<>(accountNames);
        dialog.add(accountCombo);

        dialog.add(new JLabel("Category:"));
        java.util.List<Category> categories = categoryService.getAllCategories();
        String[] categoryNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> categoryCombo = new JComboBox<>(categoryNames);
        dialog.add(categoryCombo);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            Transaction transaction = new Transaction();
            transaction.setDescription(descField.getText());
            transaction.setAmount(new BigDecimal(amountField.getText()));
            transaction.setType((String) typeCombo.getSelectedItem());
            transaction.setDate(LocalDate.parse(dateField.getText()));
            Account selectedAccount = accounts.get(accountCombo.getSelectedIndex());
            transaction.setAccount(selectedAccount);
            if (categoryCombo.getSelectedIndex() >= 0) {
                Category selectedCategory = categories.get(categoryCombo.getSelectedIndex());
                transaction.setCategory(selectedCategory);
            }
            transactionService.createTransaction(transaction);
            refresh();
            dialog.dispose();
        });
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
