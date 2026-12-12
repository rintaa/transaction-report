package com.transactionreport.report_service.dto;

public record TransactionRequest(
        Integer page,
        Integer limit,
        String sortBy,
        String sortOrder,
        TransactionFilter filters
) {}