package com.example.demo.controller;

import com.example.demo.model.Camera;
import com.example.demo.repository.CameraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/cameras")
@CrossOrigin(origins = "*") // Cumpre o requisito de "Configuração de CORS"
public class CameraController {

    @Autowired
    private CameraRepository cameraRepository;

    // READ ALL com Paginação, Ordenação e Filtro
    // Status HTTP 200 OK
    @GetMapping
    public ResponseEntity<Page<Camera>> getAllCameras(
            @RequestParam(required = false, defaultValue = "") String name,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        
        // Aplica o filtro pelo nome, paginado e ordenado
        Page<Camera> cameras = cameraRepository.findByNameContainingIgnoreCase(name, pageable);
        return ResponseEntity.ok(cameras);
    }

    // Podes manter aqui os teus outros métodos (como o de buscar por ID, etc.)
}