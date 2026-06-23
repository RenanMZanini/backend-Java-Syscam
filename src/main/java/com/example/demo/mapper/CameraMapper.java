package com.example.demo.mapper;

import com.example.demo.dto.CameraDTO;
import com.example.demo.model.Camera;
import java.util.List;

public interface CameraMapper {
    CameraDTO toDTO(Camera camera);
    List<CameraDTO> toDTOList(List<Camera> cameras);
}