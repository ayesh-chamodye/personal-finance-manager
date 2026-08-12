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
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(ModernUI.BG);

        totalBalanceLabel = createStatCardLabel("Total Balance", "$0.00", ModernUI.PRIMARY);
        monthlyIncomeLabel = createStatCardLabel("Monthly Income", "$0.00", ModernUI.SUCCESS);
        monthlyExpensesLabel = createStatCardLabel("Monthly Expenses", "$0.00", ModernUI.DANGER);
        netSavingsLabel = createStatCardLabel("Net Savings", "$0.00", ModernUI.SUCCESS);
        budgetUtilizationLabel = createStatCardLabel("Budget Utilization", "0%", ModernUI.WARNING);
        totalTransactionsLabel = createStatCardLabel("Transactions", "0", ModernUI.TEXT);

        statsPanel.add(createStatCard("Total Balance", totalBalanceLabel, ModernUI.PRIMARY));
        statsPanel.add(createStatCard("Monthly Income", monthlyIncomeLabel, ModernUI.SUCCESS));
        statsPanel.add(createStatCard("Monthly Expenses", monthlyExpensesLabel, ModernUI.DANGER));
        statsPanel.add(createStatCard("Net Savings", netSavingsLabel, new Color(34, 197, 94)));
        statsPanel.add(createStatCard("Budget Utilization", budgetUtilizationLabel, ModernUI.WARNING));
        statsPanel.add(createStatCard("Transactions", totalTransactionsLabel, ModernUI.TEXT));

        add(statsPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(ModernUI.CARD);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel tableTitle = new JLabel("Recent Transactions");
        tableTitle.setFont(ModernUI.FONT_TITLE);
        tableTitle.setForeground(ModernUI.TEXT);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        tablePanel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"Date", "Description", "Amount", "Type", "Account"};
        recentTransactionsTable = new JTable(new DefaultTableModel(columns, 0));
        tablePanel.add(ModernUI.createStyledTable(recentTransactionsTable), BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = ModernUI.createCard();
        card.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ModernUI.FONT_HEADER);
        titleLabel.setForeground(ModernUI.TEXT_SECONDARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createStatCardLabel(String title, String value, Color color) {
        return new JLabel(value);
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
