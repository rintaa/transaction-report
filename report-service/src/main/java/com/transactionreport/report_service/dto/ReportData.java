package com.transactionreport.report_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReportData(
        String filterAccount,
        BigDecimal totalCredit,
        BigDecimal totalDebit,
        BigDecimal netAmount,
        long successCount,
        long failedCount,
        List<TransactionDto> transactions,
        List<SummaryDto> summaries
) {}