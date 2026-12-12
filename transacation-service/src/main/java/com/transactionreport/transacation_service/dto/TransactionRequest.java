package com.transactionreport.transacation_service.dto;

public record TransactionRequest(
        Integer page,
        Integer limit,
        String sortBy,
        String sortOrder,
        TransactionFilter filters
) {}