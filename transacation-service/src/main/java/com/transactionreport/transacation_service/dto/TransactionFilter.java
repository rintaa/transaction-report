package com.transactionreport.transacation_service.dto;

public record TransactionFilter(
        String accountNumber,
        String referenceNo,
        String transactionType,
        String category,
        String status,
        String startDate,
        String endDate
) {}