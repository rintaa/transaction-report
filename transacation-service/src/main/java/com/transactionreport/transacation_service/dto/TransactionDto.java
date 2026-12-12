package com.transactionreport.transacation_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransactionDto {
    String getReferenceNo();
    String getAccountNumber();
    String getCustomerName();
    LocalDateTime getTransactionDate();
    String getTransactionType();
    String getCategory();
    String getDescription();
    BigDecimal getAmount();
    String getStatus();
    BigDecimal getRunningBalance();
}