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
        setSize(1400, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ModernUI.BG);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ModernUI.BG);

        JPanel menuPanel = createModernSidebar();
        mainPanel.add(menuPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ModernUI.BG);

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

    private JPanel createModernSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ModernUI.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel logoLabel = new JLabel("  Finance Manager");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 30, 0));
        sidebar.add(logoLabel);

        String[] menuItems = {
                "Dashboard", "Accounts", "Transactions", "Categories",
                "Budgets", "Savings Goals", "Recurring Payments", "Reports & Export"
        };

        String[] keys = {
                "dashboard", "accounts", "transactions", "categories",
                "budgets", "savings-goals", "recurring-payments", "reports"
        };

        for (int i = 0; i < menuItems.length; i++) {
            JButton button = createSidebarButton(menuItems[i], keys[i]);
            sidebar.add(button);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton createSidebarButton(String text, String key) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(240, 45));
        button.setBackground(null);
        button.setForeground(new Color(148, 163, 184));
        button.setFont(ModernUI.FONT_BODY);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(ModernUI.SIDEBAR_HOVER)) {
                    button.setBackground(ModernUI.SIDEBAR_HOVER);
                    button.setForeground(Color.WHITE);
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(ModernUI.PRIMARY)) {
                    button.setBackground(null);
                    button.setForeground(new Color(148, 163, 184));
                }
            }
        });

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showPanel(key);
                updateSidebarSelection(button);
            }
        });

        return button;
    }

    private void updateSidebarSelection(JButton selectedButton) {
        Component[] components = ((JPanel) selectedButton.getParent()).getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton btn) {
                if (btn == selectedButton) {
                    btn.setBackground(ModernUI.SIDEBAR_HOVER);
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(null);
                    btn.setForeground(new Color(148, 163, 184));
                }
            }
        }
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
