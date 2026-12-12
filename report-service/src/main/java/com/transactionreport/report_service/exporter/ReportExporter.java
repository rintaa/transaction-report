package com.transactionreport.report_service.exporter;

import com.transactionreport.report_service.dto.ReportData;

public interface ReportExporter {
    String format();
    String contentType();
    String fileExtension();
    byte[] export(ReportData data);
}