package com.finance.manager.ui;

import com.finance.manager.service.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private final DashboardPanel dashboardPanel;
    private final AccountsPanel accountsPanel;
    private final TransactionsPanel transactionsPanel;
    private final CategoriesPanel categoriesPanel;
    private final BudgetsPanel budgetsPanel;
    private final SavingsGoalsPanel savingsGoalsPanel;
    private final RecurringPaymentsPanel recurringPaymentsPanel;
    private final ReportsPanel reportsPanel;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    public MainFrame() {
        this.dashboardPanel = new DashboardPanel(new DashboardService(), new TransactionService());
        this.accountsPanel = new AccountsPanel(new AccountService());
        this.transactionsPanel = new TransactionsPanel(new TransactionService(), new AccountService(), new CategoryService());
        this.categoriesPanel = new CategoriesPanel(new CategoryService());
        this.budgetsPanel = new BudgetsPanel(new BudgetService(), new CategoryService());
        this.savingsGoalsPanel = new SavingsGoalsPanel(new SavingsGoalService());
        this.recurringPaymentsPanel = new RecurringPaymentsPanel(new RecurringPaymentService(), new CategoryService());
        this.reportsPanel = new ReportsPanel(new ReportService(), new AnalyticsService(), new TransactionService(),
                new com.finance.manager.util.CsvImportExportUtil(), new com.finance.manager.util.PdfReportUtil(), new com.finance.manager.util.CurrencyConversionUtil());

        initializeUI();
    }

    private void initializeUI() {
        setTitle("Personal Finance Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel menuPanel = createMenuPanel();
        mainPanel.add(menuPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(accountsPanel, "accounts");
        contentPanel.add(transactionsPanel, "transactions");
        contentPanel.add(categoriesPanel, "categories");
        contentPanel.add(budgetsPanel, "budgets");
        contentPanel.add(savingsGoalsPanel, "savings-goals");
        contentPanel.add(recurringPaymentsPanel, "recurring-payments");
        contentPanel.add(reportsPanel, "reports");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(44, 62, 80));
        panel.setPreferredSize(new Dimension(200, 0));

        String[] menuItems = {
                "Dashboard", "Accounts", "Transactions", "Categories",
                "Budgets", "Savings Goals", "Recurring Payments", "Reports & Export"
        };

        String[] keys = {
                "dashboard", "accounts", "transactions", "categories",
                "budgets", "savings-goals", "recurring-payments", "reports"
        };

        for (int i = 0; i < menuItems.length; i++) {
            JButton button = new JButton(menuItems[i]);
            button.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(200, 40));
            button.setBackground(new Color(52, 73, 94));
            button.setForeground(Color.WHITE);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            final String key = keys[i];
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showPanel(key);
                }
            });
            panel.add(Box.createRigidArea(new Dimension(0, 5)));
            panel.add(button);
        }

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void showPanel(String key) {
        cardLayout.show(contentPanel, key);

        switch (key) {
            case "dashboard":
                dashboardPanel.refresh();
                break;
            case "accounts":
                accountsPanel.refresh();
                break;
            case "transactions":
                transactionsPanel.refresh();
                break;
            case "categories":
                categoriesPanel.refresh();
                break;
            case "budgets":
                budgetsPanel.refresh();
                break;
            case "savings-goals":
                savingsGoalsPanel.refresh();
                break;
            case "recurring-payments":
                recurringPaymentsPanel.refresh();
                break;
            case "reports":
                reportsPanel.refresh();
                break;
        }
    }
}
