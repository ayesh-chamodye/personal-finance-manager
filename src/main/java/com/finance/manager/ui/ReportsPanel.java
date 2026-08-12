package com.finance.manager.ui;

import com.finance.manager.service.*;
import com.finance.manager.util.CsvImportExportUtil;
import com.finance.manager.util.PdfReportUtil;
import com.finance.manager.util.CurrencyConversionUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;

public class ReportsPanel extends JPanel {
    private final ReportService reportService;
    private final AnalyticsService analyticsService;
    private final TransactionService transactionService;
    private final CsvImportExportUtil csvUtil;
    private final PdfReportUtil pdfUtil;
    private final CurrencyConversionUtil currencyUtil;

    public ReportsPanel(ReportService reportService, AnalyticsService analyticsService,
                        TransactionService transactionService, CsvImportExportUtil csvUtil,
                        PdfReportUtil pdfUtil, CurrencyConversionUtil currencyUtil) {
        this.reportService = reportService;
        this.analyticsService = analyticsService;
        this.transactionService = transactionService;
        this.csvUtil = csvUtil;
        this.pdfUtil = pdfUtil;
        this.currencyUtil = currencyUtil;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridLayout(5, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton monthlyReportButton = new JButton("Generate Monthly Report");
        monthlyReportButton.addActionListener(e -> generateMonthlyReport());
        add(monthlyReportButton);

        JButton analyticsButton = new JButton("View Analytics");
        analyticsButton.addActionListener(e -> viewAnalytics());
        add(analyticsButton);

        JButton exportCsvButton = new JButton("Export Transactions to CSV");
        exportCsvButton.addActionListener(e -> exportCsv());
        add(exportCsvButton);

        JButton importCsvButton = new JButton("Import Transactions from CSV");
        importCsvButton.addActionListener(e -> importCsv());
        add(importCsvButton);

        JButton convertCurrencyButton = new JButton("Convert Currency");
        convertCurrencyButton.addActionListener(e -> convertCurrency());
        add(convertCurrencyButton);
    }

    private void generateMonthlyReport() {
        String year = JOptionPane.showInputDialog(this, "Enter year:", "2024");
        String month = JOptionPane.showInputDialog(this, "Enter month (1-12):", "1");
        try {
            java.util.Map<String, Object> report = reportService.getMonthlyReport(
                    Integer.parseInt(year), Integer.parseInt(month));
            JTextArea textArea = new JTextArea(20, 60);
            textArea.setText(report.toString());
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, "Monthly Report", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewAnalytics() {
        String startDate = JOptionPane.showInputDialog(this, "Start date (YYYY-MM-DD):", "2024-01-01");
        String endDate = JOptionPane.showInputDialog(this, "End date (YYYY-MM-DD):", "2024-12-31");
        try {
            java.util.Map<String, Object> analytics = analyticsService.getAnalytics(
                    java.time.LocalDate.parse(startDate), java.time.LocalDate.parse(endDate));
            JTextArea textArea = new JTextArea(20, 60);
            textArea.setText(analytics.toString());
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, "Analytics", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("transactions.csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.util.List<com.finance.manager.model.Transaction> transactions =
                        transactionService.getAllTransactions();
                csvUtil.exportTransactionsToCsv(transactions, fileChooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Exported successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importCsv() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                csvUtil.importTransactionsFromCsv(fileChooser.getSelectedFile(), transaction -> {
                    System.out.println("Imported: " + transaction);
                });
                JOptionPane.showMessageDialog(this, "Import completed!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void convertCurrency() {
        String amountStr = JOptionPane.showInputDialog(this, "Amount:");
        String from = JOptionPane.showInputDialog(this, "From currency (USD, EUR, GBP, JPY):");
        String to = JOptionPane.showInputDialog(this, "To currency (USD, EUR, GBP, JPY):");
        try {
            BigDecimal result = currencyUtil.convert(new BigDecimal(amountStr), from, to);
            JOptionPane.showMessageDialog(this, "Result: " + result);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
    }
}
