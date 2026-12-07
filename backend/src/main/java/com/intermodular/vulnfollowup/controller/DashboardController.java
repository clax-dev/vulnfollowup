package com.intermodular.vulnfollowup.controller;

import com.intermodular.vulnfollowup.dto.dashboard.DashboardSummaryResponse;
import com.intermodular.vulnfollowup.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Métricas para la pantalla principal de los clientes. Lo consultan todos los roles.
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }
}
