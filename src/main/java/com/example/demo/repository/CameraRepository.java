package com.example.demo.repository;

import com.example.demo.model.Camera;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CameraRepository extends JpaRepository<Camera, UUID> {
    Optional<Camera> findByDeviceIp(String deviceIp);
    List<Camera> findByUserId(UUID userId);
    List<Camera> findByUserCompanyId(UUID companyId);
    
    // Método que estava a faltar e que o seu CameraController usa
    Page<Camera> findByNameContainingIgnoreCase(String name, Pageable pageable);
}