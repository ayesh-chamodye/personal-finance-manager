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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Account");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Type", "Currency", "Balance", "Created At"};
        tableModel = new DefaultTableModel(columns, 0);
        accountsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(accountsTable);

        add(scrollPane, BorderLayout.CENTER);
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
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Account", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        dialog.add(nameField);

        dialog.add(new JLabel("Type:"));
        String[] types = {"CHECKING", "SAVINGS", "CREDIT", "CASH"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        dialog.add(typeCombo);

        dialog.add(new JLabel("Currency:"));
        JTextField currencyField = new JTextField("USD");
        dialog.add(currencyField);

        dialog.add(new JLabel("Balance:"));
        JTextField balanceField = new JTextField("0");
        dialog.add(balanceField);

        JButton saveButton = new JButton("Save");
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
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
