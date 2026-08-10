package com.finance.manager.controller;

import com.finance.manager.util.BackupUtil;
import com.finance.manager.util.CsvImportExportUtil;
import com.finance.manager.util.CurrencyConversionUtil;
import com.finance.manager.util.PdfReportUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/export-import")
@CrossOrigin(origins = "*")
public class ExportImportController {
    private final CsvImportExportUtil csvUtil;
    private final PdfReportUtil pdfUtil;
    private final CurrencyConversionUtil currencyUtil;
    private final BackupUtil backupUtil;

    public ExportImportController(CsvImportExportUtil csvUtil, PdfReportUtil pdfUtil, CurrencyConversionUtil currencyUtil, BackupUtil backupUtil) {
        this.csvUtil = csvUtil;
        this.pdfUtil = pdfUtil;
        this.currencyUtil = currencyUtil;
        this.backupUtil = backupUtil;
    }

    @PostMapping(value = "/csv/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestBody List<com.finance.manager.model.Transaction> transactions) throws Exception {
        File tempFile = File.createTempFile("transactions", ".csv");
        csvUtil.exportTransactionsToCsv(transactions, tempFile);
        byte[] bytes = java.nio.file.Files.readAllBytes(tempFile.toPath());
        tempFile.delete();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }

    @PostMapping(value = "/csv/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> importCsv(@RequestParam("file") MultipartFile file) throws Exception {
        File tempFile = File.createTempFile("import", ".csv");
        tempFile.deleteOnExit();
        file.transferTo(tempFile);
        csvUtil.importTransactionsFromCsv(tempFile, transaction -> {
            System.out.println("Imported: " + transaction);
        });
        tempFile.delete();
        return ResponseEntity.ok("CSV imported successfully");
    }

    @PostMapping("/pdf/report")
    public ResponseEntity<byte[]> generatePdfReport(@RequestBody java.util.Map<String, Object> request) throws Exception {
        List<com.finance.manager.model.Transaction> transactions = (List<com.finance.manager.model.Transaction>) request.get("transactions");
        BigDecimal totalIncome = new BigDecimal(request.get("totalIncome").toString());
        BigDecimal totalExpenses = new BigDecimal(request.get("totalExpenses").toString());
        BigDecimal netSavings = new BigDecimal(request.get("netSavings").toString());

        File tempFile = File.createTempFile("report", ".pdf");
        pdfUtil.generateMonthlyReportPdf(transactions, totalIncome, totalExpenses, netSavings, tempFile);
        byte[] bytes = java.nio.file.Files.readAllBytes(tempFile.toPath());
        tempFile.delete();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=monthly-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/currency/convert")
    public ResponseEntity<BigDecimal> convertCurrency(@RequestParam BigDecimal amount, @RequestParam String from, @RequestParam String to) {
        return ResponseEntity.ok(currencyUtil.convert(amount, from, to));
    }

    @PostMapping("/backup")
    public ResponseEntity<String> backupDatabase(@RequestParam String databaseName, @RequestParam String backupPath) {
        try {
            backupUtil.backupDatabase(databaseName, backupPath);
            return ResponseEntity.ok("Database backup completed successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Backup failed: " + e.getMessage());
        }
    }
}
