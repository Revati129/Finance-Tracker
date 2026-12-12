package com.finance.controller;

import com.finance.service.AuthService;
import com.finance.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for generating and downloading expense reports.
 * Supports CSV and PDF export formats.
 */
@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Report generation and download APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class ReportController {

    private final ReportService reportService;
    private final AuthService authService;

    public ReportController(ReportService reportService, AuthService authService) {
        this.reportService = reportService;
        this.authService = authService;
    }

    /**
     * Download expenses as CSV file.
     * GET /api/reports/csv
     */
    @GetMapping("/csv")
    @Operation(summary = "Export CSV", description = "Download all expenses as a CSV file")
    public ResponseEntity<byte[]> exportCsv(Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        byte[] csvData = reportService.generateCsvReport(userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses_report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    /**
     * Download expenses as PDF file.
     * GET /api/reports/pdf
     */
    @GetMapping("/pdf")
    @Operation(summary = "Export PDF", description = "Download all expenses as a PDF report")
    public ResponseEntity<byte[]> exportPdf(Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        byte[] pdfData = reportService.generatePdfReport(userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfData);
    }
}
