package com.transactionreport.transacation_service.dto;

import java.util.List;

public record TransactionResponse(
        int page,
        int limit,
        long totalData,
        int totalPages,
        List<TransactionDto> transactions,
        List<SummaryDto> summaries
) {}