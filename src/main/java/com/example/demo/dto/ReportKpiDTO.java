package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportKpiDTO {
    private double totalStorageGb;
    private long totalRecordings;
    private int totalCameras;
    private int retentionDays;
    private double avgDailyGb;
    private String lastRecordingTime;
    private double diskTotalGb;
    private double diskFreeGb;
    private int estimatedDaysUntilFull;
}
