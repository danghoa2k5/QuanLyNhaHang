/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.util;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.JTable;

/**
 * Xuat du lieu JTable ra file CSV (mo duoc bang Microsoft Excel, giu dung tieng Viet).
 */
public final class ExportUtil {
    private ExportUtil() { }

    /**
     * Ghi toan bo du lieu dang hien thi (da loc/sap xep) cua bang ra file CSV.
     * @param table JTable can xuat
     * @param file  file dich (.csv)
     */
    public static void exportToCsv(JTable table, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                Files.newOutputStream(file.toPath()), StandardCharsets.UTF_8))) {
            pw.print('﻿'); // BOM de Excel nhan dien UTF-8
            int cols = table.getColumnCount();
            for (int c = 0; c < cols; c++) {
                pw.print(escape(table.getColumnName(c)));
                pw.print(c < cols - 1 ? "," : "\r\n");
            }
            for (int r = 0; r < table.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    Object v = table.getValueAt(r, c);
                    pw.print(escape(v == null ? "" : v.toString()));
                    pw.print(c < cols - 1 ? "," : "\r\n");
                }
            }
        }
    }

    private static String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
