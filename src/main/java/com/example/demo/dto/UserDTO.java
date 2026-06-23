package com.example.demo.dto;

import lombok.Data;
import java.util.UUID;

/**
 * DTO de representação do usuário para listagem (GET /api/users).
 * Não expõe senha nem dados sensíveis da empresa.
 */
@Data
public class UserDTO {
    private UUID id;
    private String name;
    private String email;
    private String role;
    private boolean active;
    private UUID companyId;
    private String companyName;
}
