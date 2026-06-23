package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SystemStatusDTO {
    private String host;
    private boolean connected;
    private long uptimeSeconds;
    private long totalSpaceBytes;
    private long usableSpaceBytes;
    private long totalCameras;
    private long activeCameras;
    private long totalVideoRecords;
}
