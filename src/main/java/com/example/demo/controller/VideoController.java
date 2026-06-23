package com.example.demo.controller;

import com.example.demo.dto.VideoRecordDTO;
import com.example.demo.mapper.VideoRecordMapper;
import com.example.demo.model.Camera;
import com.example.demo.model.VideoRecord;
import com.example.demo.repository.CameraRepository;
import com.example.demo.repository.VideoRecordRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoRecordRepository videoRepo;
    private final CameraRepository cameraRepo;
    private final VideoRecordMapper videoMapper;

    public VideoController(VideoRecordRepository videoRepo, CameraRepository cameraRepo, VideoRecordMapper videoMapper) {
        this.videoRepo = videoRepo;
        this.cameraRepo = cameraRepo;
        this.videoMapper = videoMapper;
    }

    // Rota 1: Busca todos os vídeos (Já existia)
    @GetMapping
    public ResponseEntity<List<VideoRecordDTO>> getAllVideos() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        
        List<VideoRecord> videos;
        if (isSuperAdmin) {
            videos = videoRepo.findAll();
        } else {
            UUID tenantId = (UUID) auth.getDetails();
            List<Camera> cameras = cameraRepo.findByUserCompanyId(tenantId);
            videos = cameras.stream()
                    .flatMap(c -> videoRepo.findByCameraId(c.getId()).stream())
                    .collect(Collectors.toList());
        }

        if (videos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<VideoRecordDTO> dtos = videos.stream()
                .map(videoMapper::toDto)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(dtos);
    }

    // Rota 2: Busca vídeos apenas da Câmera clicada no React
    @GetMapping("/camera/{cameraId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<VideoRecordDTO>> getVideosByCamera(@PathVariable UUID cameraId) {
        
        List<VideoRecord> records = videoRepo.findByCameraId(cameraId);

        if (records.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<VideoRecordDTO> dtos = videoMapper.toDtoList(records);
        return ResponseEntity.ok(dtos);
    }

    // Rota 3: FAZ O STREAMING DO ARQUIVO MP4! (É isto que dá vida ao Player)
    @GetMapping("/stream/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> streamVideo(@PathVariable UUID id) {
        // Encontra o registo do vídeo na base de dados
        VideoRecord video = videoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vídeo não encontrado no banco de dados"));

        try {
            // Vai fisicamente à pasta do Linux buscar o ficheiro
            Path filePath = Paths.get(video.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            // Se o ficheiro existir e o Linux permitir leitura
            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        // Envia os pacotes de vídeo "partidos" para carregar rápido (Streaming)
                        .contentType(MediaType.parseMediaType("video/mp4"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + video.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}