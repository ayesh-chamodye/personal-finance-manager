package com.finance.manager.ui;

import com.finance.manager.model.SavingsGoal;
import com.finance.manager.service.SavingsGoalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsGoalsPanel extends JPanel {
    private final SavingsGoalService savingsGoalService;

    private DefaultTableModel tableModel;
    private JTable goalsTable;

    public SavingsGoalsPanel(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        JButton addButton = ModernUI.createPrimaryButton("+ Add Goal");
        addButton.addActionListener(e -> showAddDialog());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(ModernUI.BG);
        topPanel.add(addButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Target Amount", "Current Amount", "Target Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        goalsTable = new JTable(tableModel);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(ModernUI.CARD);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        tableContainer.add(ModernUI.createStyledTable(goalsTable), BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<SavingsGoal> goals = savingsGoalService.getAllGoals();
            for (SavingsGoal goal : goals) {
                tableModel.addRow(new Object[]{
                        goal.getName(),
                        goal.getTargetAmount(),
                        goal.getCurrentAmount(),
                        goal.getTargetDate(),
                        goal.getStatus()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = ModernUI.createStyledDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Savings Goal");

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
        formPanel.add(createLabel("Target Amount:"), gbc);
        gbc.gridx = 1;
        JTextField targetField = createTextField();
        formPanel.add(targetField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Target Date:"), gbc);
        gbc.gridx = 1;
        JTextField dateField = createTextField(LocalDate.now().plusMonths(6).toString());
        formPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextArea descArea = new JTextArea(4, 15);
        descArea.setLineWrap(true);
        descArea.setFont(ModernUI.FONT_BODY);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernUI.BORDER));
        formPanel.add(scrollPane, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Status:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"ACTIVE", "COMPLETED", "PAUSED"});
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
            SavingsGoal goal = new SavingsGoal();
            goal.setName(nameField.getText());
            goal.setTargetAmount(new BigDecimal(targetField.getText()));
            goal.setTargetDate(LocalDate.parse(dateField.getText()));
            goal.setDescription(descArea.getText());
            goal.setStatus((String) statusCombo.getSelectedItem());
            savingsGoalService.createGoal(goal);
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
