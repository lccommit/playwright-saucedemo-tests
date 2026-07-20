package com.qa.saucedemo.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExcelReporter {
    private static ExcelReporter instance;
    private Workbook workbook;
    private Sheet sheet;
    private int rowNum;
    private String filePath;

    private ExcelReporter(String filePath) {
        this.filePath = filePath;
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Test Results");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Test Case ID");
        header.createCell(1).setCellValue("Test Description");
        header.createCell(2).setCellValue("Status");
        header.createCell(3).setCellValue("Error Message");
        header.createCell(4).setCellValue("Timestamp");
        rowNum = 1;
    }

    public static ExcelReporter getInstance(String filePath) {
        if (instance == null) {
            instance = new ExcelReporter(filePath);
        }
        return instance;
    }

    public void logResult(String testId, String description, String status, String error) {
        Row row = sheet.createRow(rowNum++);
        row.createCell(0).setCellValue(testId);
        row.createCell(1).setCellValue(description);
        row.createCell(2).setCellValue(status);
        row.createCell(3).setCellValue(error.isEmpty() ? "" : error);
        row.createCell(4).setCellValue(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    public void save() {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}