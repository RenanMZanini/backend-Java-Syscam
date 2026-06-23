package com.example.demo.controller;

import com.example.demo.dto.SystemStatusDTO;
import com.example.demo.repository.CameraRepository;
import com.example.demo.repository.VideoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    @Value("${syscam.storage.root}")
    private String storageRoot;

    @Autowired
    private CameraRepository cameraRepo;

    @Autowired
    private VideoRecordRepository videoRepo;

    @GetMapping("/status")
    public ResponseEntity<SystemStatusDTO> getStatus() {
        File storageDir = new File(storageRoot);

        long totalSpace = storageDir.getTotalSpace();
        long usableSpace = storageDir.getUsableSpace();
        
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        long totalCameras = cameraRepo.count();
        long activeCameras = cameraRepo.findAll().stream()
                .filter(c -> "online".equals(c.getStatus()))
                .count();

        long totalVideos = videoRepo.count();

        String hostname = "unknown";
        try {
            hostname = InetAddress.getLocalHost().getHostName();
        } catch (Exception ignored) {}

        SystemStatusDTO status = SystemStatusDTO.builder()
                .host(hostname)
                .connected(true)
                .uptimeSeconds(uptimeMs / 1000)
                .totalSpaceBytes(totalSpace)
                .usableSpaceBytes(usableSpace)
                .totalCameras(totalCameras)
                .activeCameras(activeCameras)
                .totalVideoRecords(totalVideos)
                .build();

        return ResponseEntity.ok(status);
    }
}
