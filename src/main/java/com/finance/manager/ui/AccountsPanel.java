package com.finance.manager.ui;

import com.finance.manager.model.Account;
import com.finance.manager.service.AccountService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class AccountsPanel extends JPanel {
    private final AccountService accountService;

    private JTable accountsTable;
    private DefaultTableModel tableModel;

    public AccountsPanel(AccountService accountService) {
        this.accountService = accountService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        JButton addButton = ModernUI.createPrimaryButton("+ Add Account");
        addButton.addActionListener(e -> showAddDialog());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(ModernUI.BG);
        topPanel.add(addButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Type", "Currency", "Balance", "Created At"};
        tableModel = new DefaultTableModel(columns, 0);
        accountsTable = new JTable(tableModel);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(ModernUI.CARD);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        tableContainer.add(ModernUI.createStyledTable(accountsTable), BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<Account> accounts = accountService.getAllAccounts();
            for (Account account : accounts) {
                tableModel.addRow(new Object[]{
                        account.getName(),
                        account.getType(),
                        account.getCurrency(),
                        account.getBalance(),
                        account.getCreatedAt()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = ModernUI.createStyledDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Account");

        JPanel formPanel = ModernUI.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = createTextField();
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Type:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"CHECKING", "SAVINGS", "CREDIT", "CASH"});
        styleFormField(typeCombo);
        formPanel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Currency:"), gbc);
        gbc.gridx = 1;
        JTextField currencyField = createTextField("USD");
        formPanel.add(currencyField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Initial Balance:"), gbc);
        gbc.gridx = 1;
        JTextField balanceField = createTextField("0");
        formPanel.add(balanceField, gbc);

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
            Account account = new Account();
            account.setName(nameField.getText());
            account.setType((String) typeCombo.getSelectedItem());
            account.setCurrency(currencyField.getText());
            account.setBalance(new BigDecimal(balanceField.getText()));
            accountService.createAccount(account);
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

    private void styleFormField(JComponent component) {
        ModernUI.styleFormField(component);
    }
}
