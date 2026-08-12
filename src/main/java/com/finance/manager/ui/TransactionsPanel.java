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
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        JButton addButton = ModernUI.createPrimaryButton("+ Add Transaction");
        addButton.addActionListener(e -> showAddDialog());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(ModernUI.BG);
        topPanel.add(addButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Date", "Description", "Amount", "Type", "Account", "Category"};
        tableModel = new DefaultTableModel(columns, 0);
        transactionsTable = new JTable(tableModel);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(ModernUI.CARD);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        tableContainer.add(ModernUI.createStyledTable(transactionsTable), BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);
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
        JDialog dialog = ModernUI.createStyledDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Transaction");
        dialog.setSize(600, 500);

        JPanel formPanel = ModernUI.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = createTextField();
        formPanel.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Amount:"), gbc);
        gbc.gridx = 1;
        JTextField amountField = createTextField();
        formPanel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Type:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        ModernUI.styleFormField(typeCombo);
        formPanel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Date:"), gbc);
        gbc.gridx = 1;
        JTextField dateField = createTextField(LocalDate.now().toString());
        formPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Account:"), gbc);
        gbc.gridx = 1;
        java.util.List<Account> accounts = accountService.getAllAccounts();
        String[] accountNames = accounts.stream().map(Account::getName).toArray(String[]::new);
        JComboBox<String> accountCombo = new JComboBox<>(accountNames);
        ModernUI.styleFormField(accountCombo);
        formPanel.add(accountCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        java.util.List<Category> categories = categoryService.getAllCategories();
        String[] categoryNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> categoryCombo = new JComboBox<>(categoryNames);
        ModernUI.styleFormField(categoryCombo);
        formPanel.add(categoryCombo, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(ModernUI.CARD);
        JButton saveButton = ModernUI.createPrimaryButton("Save");
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(ModernUI.BORDER);
        cancelButton.setForeground(ModernUI.TEXT);
        cancelButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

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

        dialog.setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ModernUI.FONT_BOLD);
        label.setForeground(ModernUI.TEXT);
        return label;
    }

    private JTextField createTextField(String defaultValue) {
        JTextField field = new JTextField(defaultValue, 15);
        ModernUI.styleFormField(field);
        return field;
    }

    private JTextField createTextField() {
        return createTextField("");
    }
}
