package com.transactionreport.report_service.service;

import com.transactionreport.report_service.dto.ReportData;
import com.transactionreport.report_service.dto.ReportRequest;
import com.transactionreport.report_service.dto.TransactionDto;
import com.transactionreport.report_service.dto.TransactionFilter;
import com.transactionreport.report_service.dto.TransactionRequest;
import com.transactionreport.report_service.dto.TransactionResponse;
import com.transactionreport.report_service.exporter.ReportExporter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final RestClient restClient;
    private final Map<String, ReportExporter> exporters;

    public ReportService(RestClient transactionRestClient, List<ReportExporter> exporterList) {
        this.restClient = transactionRestClient;
        this.exporters = exporterList.stream()
                .collect(Collectors.toMap(e -> e.format().toUpperCase(), Function.identity()));
    }

    public ExportResult exportTransactions(ReportRequest request) {
        String format = (request != null && request.format() != null && !request.format().isBlank())
                ? request.format().trim().toUpperCase()
                : "PDF";

        ReportExporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Format tidak didukung: " + format + ". Gunakan PDF atau EXCEL");
        }

        int page = (request != null && request.page() != null && request.page() > 0) ? request.page() : 1;
        int limit = (request != null && request.limit() != null && request.limit() > 0) ? request.limit() : 1000;
        String sortBy = (request != null && request.sortBy() != null && !request.sortBy().isBlank())
                ? request.sortBy() : "transactionDate";
        String sortOrder = (request != null && request.sortOrder() != null && !request.sortOrder().isBlank())
                ? request.sortOrder() : "desc";
        TransactionFilter filter = (request != null && request.filters() != null)
                ? request.filters()
                : new TransactionFilter("", "", "", "", "", "", "");

        TransactionRequest txRequest = new TransactionRequest(page, limit, sortBy, sortOrder, filter);

        TransactionResponse response = restClient.post()
                .uri("/api/v1/transactions")
                .body(txRequest)
                .retrieve()
                .body(TransactionResponse.class);

        List<TransactionDto> transactions = (response != null && response.transactions() != null)
                ? response.transactions()
                : List.of();

        // Olah ringkasan menggunakan Java Stream
        BigDecimal totalCredit = transactions.stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.status()))
                .filter(t -> "CREDIT".equalsIgnoreCase(t.transactionType()))
                .map(TransactionDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebit = transactions.stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.status()))
                .filter(t -> "DEBIT".equalsIgnoreCase(t.transactionType()))
                .map(TransactionDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long successCount = transactions.stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.status()))
                .count();

        long failedCount = transactions.stream()
                .filter(t -> !"SUCCESS".equalsIgnoreCase(t.status()))
                .count();

        BigDecimal netAmount = totalCredit.subtract(totalDebit);

        String filterAccount = (filter.accountNumber() != null && !filter.accountNumber().isBlank())
                ? filter.accountNumber().trim()
                : "ALL ACCOUNTS";

        ReportData reportData = new ReportData(
                filterAccount,
                totalCredit,
                totalDebit,
                netAmount,
                successCount,
                failedCount,
                transactions,
                (response != null && response.summaries() != null) ? response.summaries() : List.of()
        );

        byte[] fileBytes = exporter.export(reportData);
        String fileTag = filterAccount.equals("ALL ACCOUNTS") ? "all" : filterAccount;
        String filename = "transactions-" + fileTag + exporter.fileExtension();

        return new ExportResult(filename, exporter.contentType(), fileBytes);
    }

    public record ExportResult(String filename, String contentType, byte[] content) {}
}