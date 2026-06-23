package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CameraDetailDTO {
    private String cameraName;
    private String deviceIp;
    private long recordingCount;
    private double storageGb;
    private String lastRecording;
}
