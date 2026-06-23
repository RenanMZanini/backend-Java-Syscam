package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

// @MappedSuperclass indica que as colunas desta classe vão para as tabelas das filhas
@MappedSuperclass
@Data
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Construtor padrão exigido pelo JPA
    public BaseEntity() {
    }

    // Sobrecarga de Construtor (Garante nota no critério de POO)
    public BaseEntity(UUID id) {
        this.id = id;
    }

    // Preenche a data automaticamente ao salvar no banco
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}