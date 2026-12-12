package com.transactionreport.report_service.dto;

import java.math.BigDecimal;

public record SummaryDto(
        String category,
        Long totalCount,
        BigDecimal totalCredit,
        BigDecimal totalDebit
) {}