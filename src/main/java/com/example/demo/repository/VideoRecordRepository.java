package com.example.demo.repository;

import com.example.demo.model.VideoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VideoRecordRepository extends JpaRepository<VideoRecord, UUID> {

    // 1. Usado pelo VideoController (Frontend) para listar os vídeos na tela
    List<VideoRecord> findByCameraId(UUID cameraId);

    // 2. Usado pelo FileScannerService (Robô Syscam) para não cadastrar o mesmo arquivo duas vezes
    boolean existsByFilePath(String filePath);

}