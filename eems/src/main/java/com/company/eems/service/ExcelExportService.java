package com.company.eems.service;

import com.company.eems.dto.*;
import com.company.eems.entity.Expense;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public byte[] exportExpensesToExcel(List<Expense> expenses) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Expenses");

            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] columns = {
                "ID", "Employee ID", "Employee Name", "Manager ID", "Manager Name",
                "Amount", "Category", "Expense Date", "Description", "Status",
                "Submitted At", "Updated At"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            int rowNum = 1;
            for (Expense expense : expenses) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(expense.getId());
                row.createCell(1).setCellValue(expense.getEmployee().getEmployeeId());
                row.createCell(2).setCellValue(expense.getEmployee().getFullName());
                row.createCell(3).setCellValue(expense.getManager().getEmployeeId());
                row.createCell(4).setCellValue(expense.getManager().getFullName());

                Cell amountCell = row.createCell(5);
                amountCell.setCellValue(expense.getAmount().doubleValue());
                amountCell.setCellStyle(currencyStyle);

                row.createCell(6).setCellValue(expense.getCategory());

                Cell expenseDateCell = row.createCell(7);
                expenseDateCell.setCellValue(expense.getExpenseDate().format(DATE_FORMATTER));
                expenseDateCell.setCellStyle(dateStyle);

                row.createCell(8).setCellValue(expense.getDescription());
                row.createCell(9).setCellValue(expense.getStatus().toString());

                Cell submittedCell = row.createCell(10);
                submittedCell.setCellValue(expense.getCreatedAt().format(DATETIME_FORMATTER));
                submittedCell.setCellStyle(dateStyle);

                Cell updatedCell = row.createCell(11);
                updatedCell.setCellValue(expense.getUpdatedAt().format(DATETIME_FORMATTER));
                updatedCell.setCellStyle(dateStyle);
            }

            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportCategoryReportToExcel(List<CategoryReportResponse> categories) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Category Report");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {
                "Category", "Total Count", "Total Amount", "Submitted", "Approved",
                "Rejected", "Paid", "Average Amount"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowNum = 1;
            for (CategoryReportResponse category : categories) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(category.getCategory());
                row.createCell(1).setCellValue(category.getTotalCount());

                Cell totalAmountCell = row.createCell(2);
                totalAmountCell.setCellValue(category.getTotalAmount().doubleValue());
                totalAmountCell.setCellStyle(currencyStyle);

                row.createCell(3).setCellValue(category.getSubmittedCount());
                row.createCell(4).setCellValue(category.getApprovedCount());
                row.createCell(5).setCellValue(category.getRejectedCount());
                row.createCell(6).setCellValue(category.getPaidCount());

                Cell avgAmountCell = row.createCell(7);
                avgAmountCell.setCellValue(category.getAverageAmount().doubleValue());
                avgAmountCell.setCellStyle(currencyStyle);
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportEmployeeReportToExcel(List<EmployeeReportResponse> employees) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Employee Report");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {
                "Employee ID", "Employee Name", "Email", "Total Expenses", "Total Amount",
                "Submitted", "Approved", "Rejected", "Paid", "Total Paid Amount"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowNum = 1;
            for (EmployeeReportResponse employee : employees) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(employee.getEmployeeId());
                row.createCell(1).setCellValue(employee.getEmployeeName());
                row.createCell(2).setCellValue(employee.getEmployeeEmail());
                row.createCell(3).setCellValue(employee.getTotalExpenses());

                Cell totalAmountCell = row.createCell(4);
                totalAmountCell.setCellValue(employee.getTotalAmount().doubleValue());
                totalAmountCell.setCellStyle(currencyStyle);

                row.createCell(5).setCellValue(employee.getSubmittedCount());
                row.createCell(6).setCellValue(employee.getApprovedCount());
                row.createCell(7).setCellValue(employee.getRejectedCount());
                row.createCell(8).setCellValue(employee.getPaidCount());

                Cell paidAmountCell = row.createCell(9);
                paidAmountCell.setCellValue(employee.getTotalPaidAmount().doubleValue());
                paidAmountCell.setCellStyle(currencyStyle);
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportManagerReportToExcel(List<ManagerReportResponse> managers) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Manager Report");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {
                "Manager ID", "Manager Name", "Email", "Total Reviewed", "Approved",
                "Rejected", "Total Approved Amount", "Total Rejected Amount", "Approval Rate %"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowNum = 1;
            for (ManagerReportResponse manager : managers) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(manager.getManagerId());
                row.createCell(1).setCellValue(manager.getManagerName());
                row.createCell(2).setCellValue(manager.getManagerEmail());
                row.createCell(3).setCellValue(manager.getTotalExpensesReviewed());
                row.createCell(4).setCellValue(manager.getApprovedCount());
                row.createCell(5).setCellValue(manager.getRejectedCount());

                Cell approvedAmountCell = row.createCell(6);
                approvedAmountCell.setCellValue(manager.getTotalApprovedAmount().doubleValue());
                approvedAmountCell.setCellStyle(currencyStyle);

                Cell rejectedAmountCell = row.createCell(7);
                rejectedAmountCell.setCellValue(manager.getTotalRejectedAmount().doubleValue());
                rejectedAmountCell.setCellStyle(currencyStyle);

                row.createCell(8).setCellValue(manager.getApprovalRate());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("₹#,##0.00"));
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }
}