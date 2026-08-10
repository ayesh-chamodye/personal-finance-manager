package com.finance.manager.util;

import com.finance.manager.model.Transaction;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class CsvImportExportUtil {

    public void exportTransactionsToCsv(List<Transaction> transactions, File file) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            writer.writeNext(new String[]{"ID", "Description", "Amount", "Type", "Date", "Notes", "Account", "Category"});
            for (Transaction t : transactions) {
                writer.writeNext(new String[]{
                        String.valueOf(t.getId()),
                        t.getDescription() != null ? t.getDescription() : "",
                        t.getAmount() != null ? t.getAmount().toPlainString() : "",
                        t.getType() != null ? t.getType() : "",
                        t.getDate() != null ? t.getDate().toString() : "",
                        t.getNotes() != null ? t.getNotes() : "",
                        t.getAccount() != null && t.getAccount().getName() != null ? t.getAccount().getName() : "",
                        t.getCategory() != null && t.getCategory().getName() != null ? t.getCategory().getName() : ""
                });
            }
        }
    }

    public void importTransactionsFromCsv(File file, java.util.function.Consumer<Transaction> consumer) throws Exception {
        try (com.opencsv.CSVReader reader = new com.opencsv.CSVReader(new FileReader(file))) {
            String[] line;
            reader.readNext();
            while ((line = reader.readNext()) != null) {
                Transaction transaction = new Transaction();
                if (line.length > 0 && !line[0].isEmpty()) transaction.setId(Long.parseLong(line[0]));
                if (line.length > 1) transaction.setDescription(line[1]);
                if (line.length > 2 && !line[2].isEmpty()) transaction.setAmount(new BigDecimal(line[2]));
                if (line.length > 3) transaction.setType(line[3]);
                if (line.length > 4 && !line[4].isEmpty()) transaction.setDate(LocalDate.parse(line[4]));
                if (line.length > 5) transaction.setNotes(line[5]);
                consumer.accept(transaction);
            }
        } catch (com.opencsv.exceptions.CsvValidationException e) {
            throw new IOException("CSV validation error", e);
        }
    }
}
