package com.banking.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class ExportService {

    public List<String> getAllDatabases(Connection conn) {
        List<String> databases = new java.util.ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW DATABASES")) {
            while (rs.next()) {
                String db = rs.getString(1);
                if (!db.equals("information_schema") &&
                        !db.equals("mysql") &&
                        !db.equals("performance_schema") &&
                        !db.equals("sys")) {
                    databases.add(db);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return databases;
    }

    public List<String> getTables(Connection conn, String database) {
        List<String> tables = new java.util.ArrayList<>();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("USE `" + database + "`");
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    public void exportTables(Connection conn, List<String> tables, LocalDate chosenDate) {

        String dbName = "";
        try {
            dbName = conn.getCatalog();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String folderPath = "C:/Users/saado/IdeaProjects/bankingapp";
        new File(folderPath).mkdirs();

        String fileName = folderPath + "/export_" + chosenDate + "_" + dbName + ".xlsx";
        File file = new File(fileName);

        // Always create a fresh workbook — avoids conflicts
        Workbook workbook = new XSSFWorkbook();

        for (String table : tables) {
            exportTableToSheet(conn, workbook, table);
        }

        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
            workbook.close();
            System.out.println("✅ File saved: " + fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void exportTableToSheet(Connection conn, Workbook workbook, String tableName) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM `" + tableName + "`")) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            Sheet sheet = workbook.createSheet(tableName);

            // ── Header style ──
            CellStyle headerStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(boldFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font whiteFont = workbook.createFont();
            whiteFont.setBold(true);
            whiteFont.setColor(IndexedColors.WHITE.getIndex());
            whiteFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(whiteFont);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // ── Write header row ──
            Row headerRow = sheet.createRow(0);
            for (int i = 1; i <= columnCount; i++) {
                Cell cell = headerRow.createCell(i - 1);
                cell.setCellValue(metaData.getColumnName(i));
                cell.setCellStyle(headerStyle);
            }

            // ── Alternating row style ──
            CellStyle evenStyle = workbook.createCellStyle();
            evenStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            evenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // ── Write data rows ──
            int rowIndex = 1;
            while (rs.next()) {
                Row row = sheet.createRow(rowIndex);
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    Cell cell = row.createCell(i - 1);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                    if (rowIndex % 2 == 0) {
                        cell.setCellStyle(evenStyle);
                    }
                }
                rowIndex++;
            }

            // ── Auto size columns ──
            for (int i = 0; i < columnCount; i++) {
                sheet.autoSizeColumn(i);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}