package com.transactionreport.report_service.exporter;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.transactionreport.report_service.dto.ReportData;
import com.transactionreport.report_service.dto.TransactionDto;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

@Component
public class PdfExporter implements ReportExporter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0.00");

    @Override
    public String format() {
        return "PDF";
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }

    @Override
    public String fileExtension() {
        return ".pdf";
    }

    @Override
    public byte[] export(ReportData data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(25, 55, 95));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            Paragraph title = new Paragraph("Transaction Report", titleFont);
            title.setSpacingAfter(8);
            document.add(title);

            document.add(new Paragraph("Account Filter : " + data.filterAccount(), normalFont));
            document.add(new Paragraph(
                    "Total Credit: Rp " + formatMoney(data.totalCredit()) +
                            "  |  Total Debit: Rp " + formatMoney(data.totalDebit()) +
                            "  |  Net Cashflow: Rp " + formatMoney(data.netAmount()),
                    boldFont));
            document.add(new Paragraph("Success: " + data.successCount() + " trx  |  Failed: " + data.failedCount() + " trx", normalFont));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(9);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{10f, 11f, 15f, 9f, 10f, 19f, 12f, 9f, 13f});

            String[] headers = {"Ref No", "Account", "Date", "Type", "Category", "Description", "Amount", "Status", "Running Balance"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE)));
                cell.setBackgroundColor(new Color(25, 55, 95));
                cell.setPadding(5);
                table.addCell(cell);
            }

            for (TransactionDto trx : data.transactions()) {
                table.addCell(textCell(trx.referenceNo(), normalFont));
                table.addCell(textCell(trx.accountNumber(), normalFont));
                table.addCell(textCell(trx.transactionDate() != null ? trx.transactionDate().format(DATE_FMT) : "-", normalFont));
                table.addCell(textCell(trx.transactionType(), normalFont));
                table.addCell(textCell(trx.category(), normalFont));
                table.addCell(textCell(trx.description(), normalFont));
                table.addCell(numberCell(formatMoney(trx.amount()), normalFont));
                table.addCell(textCell(trx.status(), normalFont));
                table.addCell(numberCell(formatMoney(trx.runningBalance()), normalFont));
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF report", e);
        }
    }

    private PdfPCell textCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", font));
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell numberCell(String text, Font font) {
        PdfPCell cell = textCell(text, font);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    private String formatMoney(BigDecimal value) {
        return value != null ? MONEY_FMT.format(value) : "0.00";
    }
}