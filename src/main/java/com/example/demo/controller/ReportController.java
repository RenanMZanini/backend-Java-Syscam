package com.example.demo.controller;

import com.example.demo.dto.ActivityReportDTO;
import com.example.demo.dto.CameraDetailDTO;
import com.example.demo.dto.HeatmapCellDTO;
import com.example.demo.dto.ReportKpiDTO;
import com.example.demo.dto.StorageReportDTO;
import com.example.demo.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/storage")
    public ResponseEntity<List<StorageReportDTO>> getStorageReport() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (isSuperAdmin) {
            return ResponseEntity.ok(reportService.getStorageReportGlobal());
        }

        UUID tenantId = (UUID) auth.getDetails();
        return ResponseEntity.ok(reportService.getStorageReport(tenantId));
    }

    @GetMapping("/activity")
    public ResponseEntity<List<ActivityReportDTO>> getActivityReport() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (isSuperAdmin) {
            return ResponseEntity.ok(reportService.getActivityReportGlobal());
        }

        UUID tenantId = (UUID) auth.getDetails();
        return ResponseEntity.ok(reportService.getActivityReport(tenantId));
    }

    @GetMapping("/kpis")
    public ResponseEntity<ReportKpiDTO> getKpis() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (isSuperAdmin) {
            return ResponseEntity.ok(reportService.getKpisGlobal());
        }

        UUID tenantId = (UUID) auth.getDetails();
        return ResponseEntity.ok(reportService.getKpis(tenantId));
    }

    @GetMapping("/cameras")
    public ResponseEntity<List<CameraDetailDTO>> getCameraDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (isSuperAdmin) {
            return ResponseEntity.ok(reportService.getCameraDetailsGlobal());
        }

        UUID tenantId = (UUID) auth.getDetails();
        return ResponseEntity.ok(reportService.getCameraDetails(tenantId));
    }

    @GetMapping("/heatmap")
    public ResponseEntity<List<HeatmapCellDTO>> getActivityHeatmap() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (isSuperAdmin) {
            return ResponseEntity.ok(reportService.getActivityHeatmapGlobal());
        }

        UUID tenantId = (UUID) auth.getDetails();
        return ResponseEntity.ok(reportService.getActivityHeatmap(tenantId));
    }
}
