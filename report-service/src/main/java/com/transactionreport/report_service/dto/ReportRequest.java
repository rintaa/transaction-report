package com.transactionreport.report_service.dto;

public record ReportRequest(
        String format,
        Integer page,
        Integer limit,
        String sortBy,
        String sortOrder,
        TransactionFilter filters
) {}