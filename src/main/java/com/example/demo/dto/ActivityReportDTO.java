package com.example.demo.dto;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class ActivityReportDTO {
    private String day;
    private double volume;
}