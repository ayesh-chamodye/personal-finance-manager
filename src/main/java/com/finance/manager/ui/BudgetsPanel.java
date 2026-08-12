package com.finance.manager.ui;

import com.finance.manager.model.Budget;
import com.finance.manager.model.Category;
import com.finance.manager.service.BudgetService;
import com.finance.manager.service.CategoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BudgetsPanel extends JPanel {
    private final BudgetService budgetService;
    private final CategoryService categoryService;

    private DefaultTableModel tableModel;
    private JTable budgetsTable;

    public BudgetsPanel(BudgetService budgetService, CategoryService categoryService) {
        this.budgetService = budgetService;
        this.categoryService = categoryService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Budget");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Category", "Amount", "Spent", "Start Date", "End Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        budgetsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(budgetsTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<Budget> budgets = budgetService.getAllBudgets();
            for (Budget budget : budgets) {
                tableModel.addRow(new Object[]{
                        budget.getName(),
                        budget.getCategory() != null ? budget.getCategory().getName() : "",
                        budget.getAmount(),
                        budget.getSpent(),
                        budget.getStartDate(),
                        budget.getEndDate(),
                        budget.getStatus()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Budget", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        dialog.add(nameField);

        dialog.add(new JLabel("Category:"));
        java.util.List<Category> categories = categoryService.getAllCategories();
        String[] categoryNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> categoryCombo = new JComboBox<>(categoryNames);
        dialog.add(categoryCombo);

        dialog.add(new JLabel("Amount:"));
        JTextField amountField = new JTextField();
        dialog.add(amountField);

        dialog.add(new JLabel("Start Date:"));
        JTextField startDateField = new JTextField(LocalDate.now().toString());
        dialog.add(startDateField);

        dialog.add(new JLabel("End Date:"));
        JTextField endDateField = new JTextField(LocalDate.now().plusMonths(1).toString());
        dialog.add(endDateField);

        dialog.add(new JLabel("Status:"));
        String[] statuses = {"ACTIVE", "INACTIVE"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        dialog.add(statusCombo);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            Budget budget = new Budget();
            budget.setName(nameField.getText());
            Category selectedCategory = categories.get(categoryCombo.getSelectedIndex());
            budget.setCategory(selectedCategory);
            budget.setAmount(new BigDecimal(amountField.getText()));
            budget.setStartDate(LocalDate.parse(startDateField.getText()));
            budget.setEndDate(LocalDate.parse(endDateField.getText()));
            budget.setStatus((String) statusCombo.getSelectedItem());
            budgetService.createBudget(budget);
            refresh();
            dialog.dispose();
        });
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
