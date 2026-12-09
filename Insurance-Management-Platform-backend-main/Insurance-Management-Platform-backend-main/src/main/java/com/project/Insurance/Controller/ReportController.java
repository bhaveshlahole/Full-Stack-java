package com.project.Insurance.Controller;

import com.project.Insurance.Services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin("*")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> revenue() {
        return ResponseEntity.ok(reportService.getRevenueReport());
    }

    @GetMapping("/customers")
    public ResponseEntity<Map<String, Object>> customers() {
        return ResponseEntity.ok(reportService.getCustomerReport());
    }

    @GetMapping("/agents")
    public ResponseEntity<List<Map<String, Object>>> agents() {
        return ResponseEntity.ok(reportService.getAgentPerformanceReport());
    }

    @GetMapping("/claims")
    public ResponseEntity<Map<String, Object>> claims() {
        return ResponseEntity.ok(reportService.getClaimReport());
    }

    @GetMapping("/policies")
    public ResponseEntity<Map<String, Object>> policies() {
        return ResponseEntity.ok(reportService.getPolicyReport());
    }
}
