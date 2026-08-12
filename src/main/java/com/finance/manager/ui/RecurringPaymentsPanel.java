package com.finance.manager.ui;

import com.finance.manager.model.Category;
import com.finance.manager.model.RecurringPayment;
import com.finance.manager.service.CategoryService;
import com.finance.manager.service.RecurringPaymentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RecurringPaymentsPanel extends JPanel {
    private final RecurringPaymentService recurringPaymentService;
    private final CategoryService categoryService;

    private DefaultTableModel tableModel;
    private JTable paymentsTable;

    public RecurringPaymentsPanel(RecurringPaymentService recurringPaymentService, CategoryService categoryService) {
        this.recurringPaymentService = recurringPaymentService;
        this.categoryService = categoryService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Recurring Payment");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Amount", "Frequency", "Next Due", "Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        paymentsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(paymentsTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<RecurringPayment> payments = recurringPaymentService.getAllPayments();
            for (RecurringPayment payment : payments) {
                tableModel.addRow(new Object[]{
                        payment.getName(),
                        payment.getAmount(),
                        payment.getFrequency(),
                        payment.getNextDueDate(),
                        payment.getType(),
                        payment.getStatus()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Recurring Payment", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(8, 2, 10, 10));

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        dialog.add(nameField);

        dialog.add(new JLabel("Amount:"));
        JTextField amountField = new JTextField();
        dialog.add(amountField);

        dialog.add(new JLabel("Frequency:"));
        String[] frequencies = {"DAILY", "WEEKLY", "MONTHLY", "QUARTERLY"};
        JComboBox<String> freqCombo = new JComboBox<>(frequencies);
        dialog.add(freqCombo);

        dialog.add(new JLabel("Start Date:"));
        JTextField startDateField = new JTextField(LocalDate.now().toString());
        dialog.add(startDateField);

        dialog.add(new JLabel("Next Due Date:"));
        JTextField nextDueField = new JTextField(LocalDate.now().toString());
        dialog.add(nextDueField);

        dialog.add(new JLabel("Type:"));
        String[] types = {"EXPENSE", "INCOME"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        dialog.add(typeCombo);

        dialog.add(new JLabel("Category:"));
        java.util.List<Category> categories = categoryService.getAllCategories();
        String[] categoryNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> categoryCombo = new JComboBox<>(categoryNames);
        dialog.add(categoryCombo);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            RecurringPayment payment = new RecurringPayment();
            payment.setName(nameField.getText());
            payment.setAmount(new BigDecimal(amountField.getText()));
            payment.setFrequency((String) freqCombo.getSelectedItem());
            payment.setStartDate(LocalDate.parse(startDateField.getText()));
            payment.setNextDueDate(LocalDate.parse(nextDueField.getText()));
            payment.setType((String) typeCombo.getSelectedItem());
            Category selectedCategory = categories.get(categoryCombo.getSelectedIndex());
            payment.setCategory(selectedCategory);
            recurringPaymentService.createPayment(payment);
            refresh();
            dialog.dispose();
        });
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
