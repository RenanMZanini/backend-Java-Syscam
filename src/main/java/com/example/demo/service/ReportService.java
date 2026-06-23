package com.example.demo.service;

import com.example.demo.dto.ActivityReportDTO;
import com.example.demo.dto.CameraDetailDTO;
import com.example.demo.dto.HeatmapCellDTO;
import com.example.demo.dto.ReportKpiDTO;
import com.example.demo.dto.StorageReportDTO;
import com.example.demo.model.Camera;
import com.example.demo.model.VideoRecord;
import com.example.demo.repository.CameraRepository;
import com.example.demo.repository.VideoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ReportService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ReportService.class);

    @Autowired
    private VideoRecordRepository videoRepo;

    @Autowired
    private CameraRepository cameraRepo;

    @Value("${syscam.storage.root:/tmp/syscam}")
    private String storageRootPath;

    private long getFileSize(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                return Files.size(path);
            }
        } catch (Exception e) {
            log.warn("Não foi possível ler tamanho do arquivo: {}", filePath, e);
        }
        return 0;
    }

    // ---------------------------------------------------------
    // ORIGINAL METHODS
    // ---------------------------------------------------------

    public List<StorageReportDTO> getStorageReport(UUID companyId) {
        List<Camera> cameras = cameraRepo.findByUserCompanyId(companyId);
        return buildStorageReport(cameras);
    }

    public List<StorageReportDTO> getStorageReportGlobal() {
        List<Camera> cameras = cameraRepo.findAll();
        return buildStorageReport(cameras);
    }

    private List<StorageReportDTO> buildStorageReport(List<Camera> cameras) {
        List<StorageReportDTO> report = new ArrayList<>();
        for (Camera cam : cameras) {
            long totalBytes = 0;
            List<VideoRecord> videos = videoRepo.findByCameraId(cam.getId());
            for (VideoRecord video : videos) {
                totalBytes += getFileSize(video.getFilePath());
            }
            double gb = totalBytes / (1024.0 * 1024.0 * 1024.0);
            report.add(new StorageReportDTO(cam.getName(), Math.round(gb * 100.0) / 100.0));
        }
        report.sort((a, b) -> Double.compare(b.getGb(), a.getGb()));
        return report;
    }

    public List<ActivityReportDTO> getActivityReport(UUID companyId) {
        List<Camera> cameras = cameraRepo.findByUserCompanyId(companyId);
        List<VideoRecord> videos = new ArrayList<>();
        cameras.forEach(cam -> videos.addAll(videoRepo.findByCameraId(cam.getId())));
        return buildActivityReport(videos);
    }

    public List<ActivityReportDTO> getActivityReportGlobal() {
        return buildActivityReport(videoRepo.findAll());
    }

    private List<ActivityReportDTO> buildActivityReport(List<VideoRecord> videos) {
        LocalDate today = LocalDate.now();
        LocalDate startDay = today.minusDays(6);

        Map<LocalDate, Double> dailyVolume = new LinkedHashMap<>();
        for (int i = 0; i <= 6; i++) {
            dailyVolume.put(startDay.plusDays(i), 0.0);
        }

        for (VideoRecord video : videos) {
            if (video.getRecordingTime() == null) continue;
            LocalDate recordDate = video.getRecordingTime().toLocalDate();
            if (!recordDate.isBefore(startDay) && !recordDate.isAfter(today)) {
                double gb = getFileSize(video.getFilePath()) / (1024.0 * 1024.0 * 1024.0);
                dailyVolume.put(recordDate, dailyVolume.get(recordDate) + gb);
            }
        }

        List<ActivityReportDTO> report = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E", new Locale("pt", "BR"));
        for (Map.Entry<LocalDate, Double> entry : dailyVolume.entrySet()) {
            String dayName = entry.getKey().format(formatter);
            dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1).toLowerCase();
            report.add(new ActivityReportDTO(dayName, Math.round(entry.getValue() * 100.0) / 100.0));
        }
        return report;
    }

    // ---------------------------------------------------------
    // NEW METHODS: KPIs
    // ---------------------------------------------------------

    public ReportKpiDTO getKpis(UUID companyId) {
        List<Camera> cameras = cameraRepo.findByUserCompanyId(companyId);
        List<VideoRecord> videos = new ArrayList<>();
        cameras.forEach(cam -> videos.addAll(videoRepo.findByCameraId(cam.getId())));
        return calculateKpis(cameras, videos);
    }

    public ReportKpiDTO getKpisGlobal() {
        List<Camera> cameras = cameraRepo.findAll();
        List<VideoRecord> videos = videoRepo.findAll();
        return calculateKpis(cameras, videos);
    }

    private ReportKpiDTO calculateKpis(List<Camera> cameras, List<VideoRecord> videos) {
        long totalRecordings = videos.size();
        int totalCameras = cameras.size();
        long totalBytes = 0;
        LocalDateTime oldest = null;
        LocalDateTime newest = null;

        for (VideoRecord v : videos) {
            totalBytes += getFileSize(v.getFilePath());
            if (v.getRecordingTime() != null) {
                if (oldest == null || v.getRecordingTime().isBefore(oldest)) oldest = v.getRecordingTime();
                if (newest == null || v.getRecordingTime().isAfter(newest)) newest = v.getRecordingTime();
            }
        }

        double totalStorageGb = totalBytes / (1024.0 * 1024.0 * 1024.0);
        
        int retentionDays = 0;
        if (oldest != null && newest != null) {
            retentionDays = (int) ChronoUnit.DAYS.between(oldest.toLocalDate(), LocalDate.now());
        }

        List<ActivityReportDTO> activity = buildActivityReport(videos);
        double totalVolume7Days = activity.stream().mapToDouble(ActivityReportDTO::getVolume).sum();
        double avgDailyGb = totalVolume7Days / 7.0;

        String lastRecordingTimeStr = newest != null ? newest.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "N/A";

        // Previsão de esgotamento
        double diskTotalGb = 0;
        double diskFreeGb = 0;
        int estimatedDaysUntilFull = -1;

        try {
            Path root = Paths.get(storageRootPath);
            if (Files.exists(root)) {
                FileStore store = Files.getFileStore(root);
                diskTotalGb = store.getTotalSpace() / (1024.0 * 1024.0 * 1024.0);
                diskFreeGb = store.getUsableSpace() / (1024.0 * 1024.0 * 1024.0);
                if (avgDailyGb > 0) {
                    estimatedDaysUntilFull = (int) (diskFreeGb / avgDailyGb);
                }
            }
        } catch (Exception e) {
            log.warn("Erro ao ler espaço em disco do volume {}: {}", storageRootPath, e.getMessage());
        }

        return new ReportKpiDTO(
                Math.round(totalStorageGb * 100.0) / 100.0,
                totalRecordings,
                totalCameras,
                retentionDays,
                Math.round(avgDailyGb * 100.0) / 100.0,
                lastRecordingTimeStr,
                Math.round(diskTotalGb * 100.0) / 100.0,
                Math.round(diskFreeGb * 100.0) / 100.0,
                estimatedDaysUntilFull
        );
    }

    // ---------------------------------------------------------
    // NEW METHODS: Camera Details
    // ---------------------------------------------------------

    public List<CameraDetailDTO> getCameraDetails(UUID companyId) {
        return buildCameraDetails(cameraRepo.findByUserCompanyId(companyId));
    }

    public List<CameraDetailDTO> getCameraDetailsGlobal() {
        return buildCameraDetails(cameraRepo.findAll());
    }

    private List<CameraDetailDTO> buildCameraDetails(List<Camera> cameras) {
        List<CameraDetailDTO> details = new ArrayList<>();
        for (Camera cam : cameras) {
            List<VideoRecord> videos = videoRepo.findByCameraId(cam.getId());
            long count = videos.size();
            long totalBytes = 0;
            LocalDateTime newest = null;

            for (VideoRecord v : videos) {
                totalBytes += getFileSize(v.getFilePath());
                if (v.getRecordingTime() != null) {
                    if (newest == null || v.getRecordingTime().isAfter(newest)) newest = v.getRecordingTime();
                }
            }

            double storageGb = totalBytes / (1024.0 * 1024.0 * 1024.0);
            String lastRec = newest != null ? newest.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "N/A";

            details.add(new CameraDetailDTO(
                    cam.getName(),
                    cam.getDeviceIp(),
                    count,
                    Math.round(storageGb * 100.0) / 100.0,
                    lastRec
            ));
        }
        return details;
    }

    // ---------------------------------------------------------
    // NEW METHODS: Activity Heatmap
    // ---------------------------------------------------------

    public List<HeatmapCellDTO> getActivityHeatmap(UUID companyId) {
        List<Camera> cameras = cameraRepo.findByUserCompanyId(companyId);
        List<VideoRecord> videos = new ArrayList<>();
        cameras.forEach(cam -> videos.addAll(videoRepo.findByCameraId(cam.getId())));
        return buildActivityHeatmap(videos);
    }

    public List<HeatmapCellDTO> getActivityHeatmapGlobal() {
        return buildActivityHeatmap(videoRepo.findAll());
    }

    private List<HeatmapCellDTO> buildActivityHeatmap(List<VideoRecord> videos) {
        LocalDate today = LocalDate.now();
        LocalDate startDay = today.minusDays(6);

        long[][] heatmap = new long[7][24]; // dayOfWeek (0=Dom..6=Sab) x hour (0..23)

        for (VideoRecord video : videos) {
            if (video.getRecordingTime() == null) continue;
            LocalDate recordDate = video.getRecordingTime().toLocalDate();
            if (!recordDate.isBefore(startDay) && !recordDate.isAfter(today)) {
                DayOfWeek dow = video.getRecordingTime().getDayOfWeek();
                int dayIndex = dow == DayOfWeek.SUNDAY ? 0 : dow.getValue(); // 1=Mon..7=Sun -> 0=Sun..6=Sat
                int hour = video.getRecordingTime().getHour();
                heatmap[dayIndex][hour]++;
            }
        }

        List<HeatmapCellDTO> cells = new ArrayList<>();
        for (int d = 0; d < 7; d++) {
            for (int h = 0; h < 24; h++) {
                cells.add(new HeatmapCellDTO(d, h, heatmap[d][h]));
            }
        }
        return cells;
    }
}