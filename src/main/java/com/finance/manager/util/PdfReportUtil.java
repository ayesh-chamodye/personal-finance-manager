package com.finance.manager.util;

import com.finance.manager.model.Transaction;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Component;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class PdfReportUtil {

    public void generateMonthlyReportPdf(List<Transaction> transactions, BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal netSavings, File file) throws Exception {
        PdfDocument pdfDocument = new PdfDocument(new PdfWriter(file));
        Document document = new Document(pdfDocument);

        document.add(new Paragraph("Monthly Financial Report").setFontSize(20).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("Generated on: " + LocalDate.now()).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Summary").setFontSize(14));
        document.add(new Paragraph("Total Income: " + totalIncome));
        document.add(new Paragraph("Total Expenses: " + totalExpenses));
        document.add(new Paragraph("Net Savings: " + netSavings));
        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Transactions").setFontSize(14));
        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2, 2})).useAllAvailableWidth();
        table.addHeaderCell("Description");
        table.addHeaderCell("Amount");
        table.addHeaderCell("Type");
        table.addHeaderCell("Date");

        for (Transaction t : transactions) {
            table.addCell(t.getDescription() != null ? t.getDescription() : "");
            table.addCell(t.getAmount() != null ? t.getAmount().toPlainString() : "");
            table.addCell(t.getType() != null ? t.getType() : "");
            table.addCell(t.getDate() != null ? t.getDate().toString() : "");
        }

        document.add(table);
        document.close();
    }
}
