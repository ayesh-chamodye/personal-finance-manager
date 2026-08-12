package com.finance.manager.ui;

import com.finance.manager.model.Category;
import com.finance.manager.service.CategoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoriesPanel extends JPanel {
    private final CategoryService categoryService;

    private DefaultTableModel tableModel;
    private JTable categoriesTable;

    public CategoriesPanel(CategoryService categoryService) {
        this.categoryService = categoryService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Category");
        addButton.addActionListener(e -> showAddDialog());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Type", "Color", "Description"};
        tableModel = new DefaultTableModel(columns, 0);
        categoriesTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(categoriesTable);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            java.util.List<Category> categories = categoryService.getAllCategories();
            for (Category category : categories) {
                tableModel.addRow(new Object[]{
                        category.getName(),
                        category.getType(),
                        category.getColor(),
                        category.getDescription()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Category", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        dialog.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        dialog.add(nameField);

        dialog.add(new JLabel("Type:"));
        String[] types = {"EXPENSE", "INCOME"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        dialog.add(typeCombo);

        dialog.add(new JLabel("Color:"));
        JTextField colorField = new JTextField("#607D8B");
        dialog.add(colorField);

        dialog.add(new JLabel("Description:"));
        JTextArea descArea = new JTextArea();
        dialog.add(new JScrollPane(descArea));

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            Category category = new Category();
            category.setName(nameField.getText());
            category.setType((String) typeCombo.getSelectedItem());
            category.setColor(colorField.getText());
            category.setDescription(descArea.getText());
            categoryService.createCategory(category);
            refresh();
            dialog.dispose();
        });
        dialog.add(saveButton);

        dialog.setVisible(true);
    }
}
