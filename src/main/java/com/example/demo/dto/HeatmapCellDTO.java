package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapCellDTO {
    private int dayOfWeek; // 0=Dom, 1=Seg, ..., 6=Sáb
    private int hour;      // 0-23
    private long count;    // Quantidade de gravações
}
