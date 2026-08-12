package com.finance.manager.ui;

import com.finance.manager.model.SavingsGoal;
import com.finance.manager.service.SavingsGoalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Goal");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Target Amount", "Current Amount", "Target Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        goalsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(goalsTable);

        add(scrollPane, BorderLayout.CENTER);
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
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Savings Goal", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        dialog.add(nameField);

        dialog.add(new JLabel("Target Amount:"));
        JTextField targetField = new JTextField();
        dialog.add(targetField);

        dialog.add(new JLabel("Target Date:"));
        JTextField dateField = new JTextField(LocalDate.now().plusMonths(6).toString());
        dialog.add(dateField);

        dialog.add(new JLabel("Description:"));
        JTextArea descArea = new JTextArea();
        dialog.add(new JScrollPane(descArea));

        dialog.add(new JLabel("Status:"));
        String[] statuses = {"ACTIVE", "COMPLETED", "PAUSED"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        dialog.add(statusCombo);

        JButton saveButton = new JButton("Save");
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
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
