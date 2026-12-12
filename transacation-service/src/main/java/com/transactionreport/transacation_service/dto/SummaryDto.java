package com.transactionreport.transacation_service.dto;

import java.math.BigDecimal;

public interface SummaryDto {
    String getCategory();
    Long getTotalCount();
    BigDecimal getTotalCredit();
    BigDecimal getTotalDebit();
}