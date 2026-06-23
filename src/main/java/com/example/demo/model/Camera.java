package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "cameras")
@Data
@EqualsAndHashCode(callSuper = true)
public class Camera extends BaseEntity {

    private String name; 
    
    @Column(unique = true)
    private String deviceIp; 

    private String status; // <--- ADICIONE ESTA LINHA AQUI

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; 

    @OneToMany(mappedBy = "camera", cascade = CascadeType.ALL)
    private List<VideoRecord> videoRecords;

    public Camera() {
        super();
    }

    public Camera(String name, String deviceIp) {
        super();
        this.name = name;
        this.deviceIp = deviceIp;
    }
}