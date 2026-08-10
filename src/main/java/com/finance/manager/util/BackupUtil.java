package com.finance.manager.util;

import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class BackupUtil {

    public void backupDatabase(String databaseName, String backupPath) throws IOException {
        File backupFile = new File(backupPath);
        backupFile.getParentFile().mkdirs();
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(backupFile))) {
            ZipEntry entry = new ZipEntry(databaseName + ".sql");
            zos.putNextEntry(entry);
            zos.write(("-- Backup of " + databaseName + "\n").getBytes());
            zos.closeEntry();
        }
    }
}
