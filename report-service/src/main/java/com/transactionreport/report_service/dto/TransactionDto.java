package com.transactionreport.report_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(
        String referenceNo,
        String accountNumber,
        String customerName,
        LocalDateTime transactionDate,
        String transactionType,
        String category,
        String description,
        BigDecimal amount,
        String status,
        BigDecimal runningBalance
) {}