package com.medicare.pro.controller;

import com.medicare.pro.dto.DoseDtos.ComplianceReportResponse;
import com.medicare.pro.security.CurrentUser;
import com.medicare.pro.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final CurrentUser currentUser;

    public ReportController(ReportService reportService, CurrentUser currentUser) {
        this.reportService = reportService;
        this.currentUser = currentUser;
    }

    @GetMapping("/compliance")
    public ResponseEntity<ComplianceReportResponse> compliance(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(reportService.getComplianceTrend(currentUser.getId(), days));
    }
}
