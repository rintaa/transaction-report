package com.transactionreport.transacation_service.service;

import com.transactionreport.transacation_service.dto.SummaryDto;
import com.transactionreport.transacation_service.dto.TransactionDto;
import com.transactionreport.transacation_service.dto.TransactionFilter;
import com.transactionreport.transacation_service.dto.TransactionRequest;
import com.transactionreport.transacation_service.dto.TransactionResponse;
import com.transactionreport.transacation_service.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponse getTransactions(TransactionRequest request) {
        int page = (request != null && request.page() != null && request.page() > 0) ? request.page() : 1;
        int limit = (request != null && request.limit() != null && request.limit() > 0) ? request.limit() : 10;
        int offset = (page - 1) * limit;

        String sortBy = (request != null && request.sortBy() != null && !request.sortBy().isBlank())
                ? request.sortBy().trim() : "transactionDate";
        String sortOrder = (request != null && request.sortOrder() != null && request.sortOrder().equalsIgnoreCase("asc"))
                ? "asc" : "desc";

        TransactionFilter filter = (request != null && request.filters() != null)
                ? request.filters()
                : new TransactionFilter("", "", "", "", "", "", "");

        String accountNumber = clean(filter.accountNumber(), false);
        String referenceNo = clean(filter.referenceNo(), false);
        String type = clean(filter.transactionType(), true);
        String category = clean(filter.category(), true);
        String status = clean(filter.status(), true);

        LocalDateTime startDate = parseDate(filter.startDate(), LocalDateTime.of(2000, 1, 1, 0, 0), false);
        LocalDateTime endDate = parseDate(filter.endDate(), LocalDateTime.of(2099, 12, 31, 23, 59, 59), true);

        List<TransactionDto> transactions = transactionRepository.findTransactions(
                accountNumber, referenceNo, type, category, status,
                startDate, endDate, sortBy, sortOrder, limit, offset
        );

        long totalData = transactionRepository.countTransactions(
                accountNumber, referenceNo, type, category, status, startDate, endDate
        );

        List<SummaryDto> summaries = transactionRepository.findSummary(
                accountNumber, referenceNo, type, category, status, startDate, endDate
        );

        int totalPages = (int) Math.ceil((double) totalData / limit);

        return new TransactionResponse(page, limit, totalData, totalPages, transactions, summaries);
    }

    private String clean(String value, boolean upper) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return upper ? value.trim().toUpperCase() : value.trim();
    }

    private LocalDateTime parseDate(String value, LocalDateTime defaultValue, boolean endOfDay) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return OffsetDateTime.parse(value.trim()).toLocalDateTime();
        } catch (Exception ignored) {
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (Exception ignored) {
        }
        LocalDate date = LocalDate.parse(value.trim());
        return endOfDay ? date.atTime(23, 59, 59) : date.atStartOfDay();
    }
}