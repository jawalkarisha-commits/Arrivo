package com.arrivo.controller;

import com.arrivo.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/resident/{residentId}")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('ADMIN')")
    public Map<String, Object> residentDashboard(
            @PathVariable Long residentId) {
        return dashboardService.residentDashboard(residentId);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('ORGANIZATION') or hasRole('ADMIN')")
    public Map<String, Object> organizationDashboard(
            @PathVariable Long organizationId) {
        return dashboardService.organizationDashboard(organizationId);
    }
}
