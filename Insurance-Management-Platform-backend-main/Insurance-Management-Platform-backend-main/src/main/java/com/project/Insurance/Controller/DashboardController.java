package com.project.Insurance.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.project.Insurance.Services.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin("*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboardData());
    }

    @GetMapping("/agent")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<Map<String, Object>> getAgentDashboard() {
        return ResponseEntity.ok(dashboardService.getAgentDashboardData());
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Map<String, Object>> getCustomerDashboard() {
        return ResponseEntity.ok(dashboardService.getCustomerDashboardData());
    }

    @GetMapping("/customer-growth")
    public ResponseEntity<Map<String, Long>> getCustomerGrowth(
            @RequestParam(defaultValue = "12") int months) {
        return ResponseEntity.ok(dashboardService.getCustomerGrowth(months));
    }

    @GetMapping("/monthly-report")
    public ResponseEntity<java.util.List<com.project.Insurance.Dto.MonthlyReportEntry>>
            getMonthlyReport(@RequestParam(defaultValue = "12") int months) {
        return ResponseEntity.ok(dashboardService.getMonthlyReport(months));
    }
}