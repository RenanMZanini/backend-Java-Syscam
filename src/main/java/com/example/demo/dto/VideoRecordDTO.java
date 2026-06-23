package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record VideoRecordDTO(
    UUID id,
    String fileName,
    LocalDateTime recordingTime, // Data real da gravação
    String channel,              // Canal mastigado pelo Java (Ex: "Câmera 4")
    UUID cameraId
) {}