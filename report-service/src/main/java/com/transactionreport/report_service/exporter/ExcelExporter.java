package com.transactionreport.report_service.exporter;

import com.transactionreport.report_service.dto.ReportData;
import com.transactionreport.report_service.dto.SummaryDto;
import com.transactionreport.report_service.dto.TransactionDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Component
public class ExcelExporter implements ReportExporter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public String format() {
        return "EXCEL";
    }

    @Override
    public String contentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String fileExtension() {
        return ".xlsx";
    }

    @Override
    public byte[] export(ReportData data) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);

            // Sheet 1: Transactions
            Sheet trxSheet = workbook.createSheet("Transactions");
            Row infoRow = trxSheet.createRow(0);
            infoRow.createCell(0).setCellValue("Account Filter: " + data.filterAccount());

            String[] trxHeaders = {"Ref No", "Account", "Customer", "Date", "Type", "Category", "Description", "Amount", "Status", "Running Balance"};
            Row headerRow = trxSheet.createRow(2);
            for (int i = 0; i < trxHeaders.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(trxHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 3;
            for (TransactionDto trx : data.transactions()) {
                Row row = trxSheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(trx.referenceNo());
                row.createCell(1).setCellValue(trx.accountNumber());
                row.createCell(2).setCellValue(trx.customerName());
                row.createCell(3).setCellValue(trx.transactionDate() != null ? trx.transactionDate().format(DATE_FMT) : "-");
                row.createCell(4).setCellValue(trx.transactionType());
                row.createCell(5).setCellValue(trx.category());
                row.createCell(6).setCellValue(trx.description());
                row.createCell(7).setCellValue(toDouble(trx.amount()));
                row.createCell(8).setCellValue(trx.status());
                row.createCell(9).setCellValue(toDouble(trx.runningBalance()));
            }

            int[] trxWidths = {3500, 4000, 5000, 5000, 3000, 3500, 7500, 4500, 3000, 5000};
            for (int i = 0; i < trxWidths.length; i++) {
                trxSheet.setColumnWidth(i, trxWidths[i]);
            }

            // Sheet 2: Summary
            Sheet sumSheet = workbook.createSheet("Summary");
            addSummaryRow(sumSheet, 0, "Total Credit", toDouble(data.totalCredit()));
            addSummaryRow(sumSheet, 1, "Total Debit", toDouble(data.totalDebit()));
            addSummaryRow(sumSheet, 2, "Net Cashflow", toDouble(data.netAmount()));
            addSummaryRow(sumSheet, 3, "Success Count", data.successCount());
            addSummaryRow(sumSheet, 4, "Failed Count", data.failedCount());

            String[] sumHeaders = {"Category", "Count", "Total Credit", "Total Debit"};
            Row sumHeaderRow = sumSheet.createRow(6);
            for (int i = 0; i < sumHeaders.length; i++) {
                Cell cell = sumHeaderRow.createCell(i);
                cell.setCellValue(sumHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int sumIdx = 7;
            for (SummaryDto sum : data.summaries()) {
                Row row = sumSheet.createRow(sumIdx++);
                row.createCell(0).setCellValue(sum.category());
                row.createCell(1).setCellValue(sum.totalCount() != null ? sum.totalCount() : 0);
                row.createCell(2).setCellValue(toDouble(sum.totalCredit()));
                row.createCell(3).setCellValue(toDouble(sum.totalDebit()));
            }

            for (int i = 0; i < 4; i++) {
                sumSheet.setColumnWidth(i, 4800);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate Excel report", e);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private void addSummaryRow(Sheet sheet, int rowIdx, String label, double value) {
        Row row = sheet.createRow(rowIdx);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value);
    }

    private double toDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : 0.0;
    }
}