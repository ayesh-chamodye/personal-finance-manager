package com.finance.manager.ui;

import com.finance.manager.model.Account;
import com.finance.manager.model.Transaction;
import com.finance.manager.service.DashboardService;
import com.finance.manager.service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final DashboardService dashboardService;
    private final TransactionService transactionService;

    private JLabel totalBalanceLabel;
    private JLabel monthlyIncomeLabel;
    private JLabel monthlyExpensesLabel;
    private JLabel netSavingsLabel;
    private JLabel budgetUtilizationLabel;
    private JLabel totalTransactionsLabel;
    private JTable recentTransactionsTable;

    public DashboardPanel(DashboardService dashboardService, TransactionService transactionService) {
        this.dashboardService = dashboardService;
        this.transactionService = transactionService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));

        totalBalanceLabel = createStatCard("Total Balance", "$0.00");
        monthlyIncomeLabel = createStatCard("Monthly Income", "$0.00");
        monthlyExpensesLabel = createStatCard("Monthly Expenses", "$0.00");
        netSavingsLabel = createStatCard("Net Savings", "$0.00");
        budgetUtilizationLabel = createStatCard("Budget Utilization", "0%");
        totalTransactionsLabel = createStatCard("Transactions", "0");

        statsPanel.add(totalBalanceLabel);
        statsPanel.add(monthlyIncomeLabel);
        statsPanel.add(monthlyExpensesLabel);
        statsPanel.add(netSavingsLabel);
        statsPanel.add(budgetUtilizationLabel);
        statsPanel.add(totalTransactionsLabel);

        add(statsPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Recent Transactions"));

        String[] columns = {"Date", "Description", "Amount", "Type", "Account"};
        recentTransactionsTable = new JTable(new DefaultTableModel(columns, 0));
        JScrollPane scrollPane = new JScrollPane(recentTransactionsTable);

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(new Color(44, 62, 80));
        valueLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    public void refresh() {
        try {
            Map<String, Object> data = dashboardService.getDashboardData();

            totalBalanceLabel.setText(formatCurrency((BigDecimal) data.get("totalBalance")));
            monthlyIncomeLabel.setText(formatCurrency((BigDecimal) data.get("monthlyIncome")));
            monthlyExpensesLabel.setText(formatCurrency((BigDecimal) data.get("monthlyExpenses")));
            netSavingsLabel.setText(formatCurrency((BigDecimal) data.get("netSavings")));
            budgetUtilizationLabel.setText(data.get("budgetUtilization") + "%");
            totalTransactionsLabel.setText(String.valueOf(data.get("totalTransactions")));

            DefaultTableModel model = (DefaultTableModel) recentTransactionsTable.getModel();
            model.setRowCount(0);

            List<Transaction> recent = (List<Transaction>) data.get("recentTransactions");
            if (recent != null) {
                for (Transaction t : recent) {
                    model.addRow(new Object[]{
                            t.getDate(),
                            t.getDescription(),
                            formatCurrency(t.getAmount()),
                            t.getType(),
                            t.getAccount() != null ? t.getAccount().getName() : ""
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return "$" + amount.toPlainString();
    }
}
