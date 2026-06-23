package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "video_records")
@Data
public class VideoRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String fileName; // Nome do arquivo mp4
    
    @Column(columnDefinition = "TEXT")
    private String filePath; // Caminho completo no Linux
    
    // --- NOVAS COLUNAS PARA A ARQUITETURA DEFINITIVA ---
    
    @Column(name = "channel")
    private String channel; // Canal mastigado pelo Java (Ex: "Câmera 4")

    @Column(name = "recording_time")
    private LocalDateTime recordingTime; // Data real que o vídeo foi filmado
    
    // ---------------------------------------------------

    private LocalDateTime createdAt; // Data em que o robô inseriu no banco

    @ManyToOne
    @JoinColumn(name = "camera_id")
    @JsonIgnore
    private Camera camera;

    // Método para preencher a data de processamento automaticamente antes de salvar
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}