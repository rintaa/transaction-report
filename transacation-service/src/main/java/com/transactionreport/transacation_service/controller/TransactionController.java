package com.transactionreport.transacation_service.controller;

import com.transactionreport.transacation_service.dto.TransactionRequest;
import com.transactionreport.transacation_service.dto.TransactionResponse;
import com.transactionreport.transacation_service.service.TransactionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public TransactionResponse getTransactions(@RequestBody(required = false) TransactionRequest request) {
        return transactionService.getTransactions(request);
    }
}