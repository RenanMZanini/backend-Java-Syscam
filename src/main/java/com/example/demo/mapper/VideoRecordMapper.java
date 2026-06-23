package com.example.demo.mapper;

import com.example.demo.dto.VideoRecordDTO;
import com.example.demo.model.VideoRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VideoRecordMapper {

    public VideoRecordDTO toDto(VideoRecord videoRecord) {
        if (videoRecord == null) return null;
        return new VideoRecordDTO(
                videoRecord.getId(),
                videoRecord.getFileName(),
                videoRecord.getRecordingTime(),
                videoRecord.getChannel(),
                videoRecord.getCamera() != null ? videoRecord.getCamera().getId() : null
        );
    }

    public List<VideoRecordDTO> toDtoList(List<VideoRecord> videoRecords) {
        if (videoRecords == null) return null;
        return videoRecords.stream().map(this::toDto).collect(Collectors.toList());
    }

    public VideoRecord toEntity(VideoRecordDTO dto) {
        if (dto == null) {
            return null;
        }
        VideoRecord record = new VideoRecord();
        record.setId(dto.id());
        record.setFileName(dto.fileName());
        record.setRecordingTime(dto.recordingTime());
        record.setChannel(dto.channel());
        return record;
    }
}