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
        setLayout(new GridLayout(3, 2, 15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(ModernUI.BG);

        add(createFeatureCard("Monthly Report", "Generate financial report", e -> generateMonthlyReport()));
        add(createFeatureCard("Analytics", "View spending analytics", e -> viewAnalytics()));
        add(createFeatureCard("Export CSV", "Export transactions", e -> exportCsv()));
        add(createFeatureCard("Import CSV", "Import transactions", e -> importCsv()));
        add(createFeatureCard("Convert Currency", "Currency conversion", e -> convertCurrency()));
        add(createFeatureCard("PDF Report", "Generate PDF report", e -> generatePdfReport()));
    }

    private JPanel createFeatureCard(String title, String description, java.awt.event.ActionListener listener) {
        JPanel card = ModernUI.createCard();
        card.setLayout(new BorderLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                listener.actionPerformed(null);
            }
        });

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ModernUI.FONT_BOLD);
        titleLabel.setForeground(ModernUI.TEXT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(ModernUI.FONT_BODY);
        descLabel.setForeground(ModernUI.TEXT_SECONDARY);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(ModernUI.CARD);
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void generateMonthlyReport() {
        String year = JOptionPane.showInputDialog(this, "Enter year:", "2024");
        String month = JOptionPane.showInputDialog(this, "Enter month (1-12):", "1");
        try {
            java.util.Map<String, Object> report = reportService.getMonthlyReport(
                    Integer.parseInt(year), Integer.parseInt(month));
            showResultDialog("Monthly Report", report.toString());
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
            showResultDialog("Analytics", analytics.toString());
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

    private void generatePdfReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("report.pdf"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.util.List<com.finance.manager.model.Transaction> transactions =
                        transactionService.getAllTransactions();
                BigDecimal totalIncome = transactions.stream()
                        .filter(t -> "INCOME".equals(t.getType()))
                        .map(t -> t.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalExpenses = transactions.stream()
                        .filter(t -> "EXPENSE".equals(t.getType()))
                        .map(t -> t.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal netSavings = totalIncome.subtract(totalExpenses);

                pdfUtil.generateMonthlyReportPdf(transactions, totalIncome, totalExpenses, netSavings, fileChooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "PDF generated successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showResultDialog(String title, String content) {
        JTextArea textArea = new JTextArea(20, 60);
        textArea.setText(content);
        textArea.setFont(ModernUI.FONT_BODY);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public void refresh() {
    }
}
