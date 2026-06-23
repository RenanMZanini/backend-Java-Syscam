package com.example.demo.mapper;

import com.example.demo.dto.CameraDTO;
import com.example.demo.model.Camera;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CameraMapperImpl implements CameraMapper {

    @Override
    public CameraDTO toDTO(Camera camera) {
        if (camera == null) {
            return null;
        }
        return new CameraDTO(camera.getId(), camera.getName());
    }

    @Override
    public List<CameraDTO> toDTOList(List<Camera> cameras) {
        if (cameras == null) {
            return null;
        }
        List<CameraDTO> list = new ArrayList<>(cameras.size());
        for (Camera camera : cameras) {
            list.add(toDTO(camera));
        }
        return list;
    }
}