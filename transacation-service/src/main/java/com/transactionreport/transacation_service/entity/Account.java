package com.transactionreport.transacation_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "account_type", nullable = false)
    private String accountType;

    @Column(name = "opening_balance", nullable = false)
    private BigDecimal openingBalance;

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public String getAccountType() { return accountType; }
    public BigDecimal getOpeningBalance() { return openingBalance; }
}