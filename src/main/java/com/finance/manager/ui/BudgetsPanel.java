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
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        JButton addButton = ModernUI.createPrimaryButton("+ Add Budget");
        addButton.addActionListener(e -> showAddDialog());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(ModernUI.BG);
        topPanel.add(addButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Category", "Amount", "Spent", "Start Date", "End Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        budgetsTable = new JTable(tableModel);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(ModernUI.CARD);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        tableContainer.add(ModernUI.createStyledTable(budgetsTable), BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);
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
        JDialog dialog = ModernUI.createStyledDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Budget");
        dialog.setSize(600, 500);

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
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        java.util.List<Category> categories = categoryService.getAllCategories();
        String[] categoryNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> categoryCombo = new JComboBox<>(categoryNames);
        ModernUI.styleFormField(categoryCombo);
        formPanel.add(categoryCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Amount:"), gbc);
        gbc.gridx = 1;
        JTextField amountField = createTextField();
        formPanel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        JTextField startDateField = createTextField(LocalDate.now().toString());
        formPanel.add(startDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("End Date:"), gbc);
        gbc.gridx = 1;
        JTextField endDateField = createTextField(LocalDate.now().plusMonths(1).toString());
        formPanel.add(endDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Status:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        ModernUI.styleFormField(statusCombo);
        formPanel.add(statusCombo, gbc);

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
