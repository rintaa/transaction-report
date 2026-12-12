package com.transactionreport.report_service.controller;

import com.transactionreport.report_service.dto.ReportRequest;
import com.transactionreport.report_service.service.ReportService;
import com.transactionreport.report_service.service.ReportService.ExportResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> exportTransactions(@RequestBody(required = false) ReportRequest request) {
        ExportResult result = reportService.exportTransactions(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + result.filename())
                .contentType(MediaType.parseMediaType(result.contentType()))
                .body(result.content());
    }
}