package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Payload retornado pelo endpoint {@code POST /api/auth/login}.
 *
 * <p>Inclui o token JWT e os dados essenciais do usuário para que o frontend
 * possa configurar o contexto RBAC e multi-tenant sem precisar
 * fazer uma segunda requisição {@code GET /api/users/me}.</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

    /** Token JWT assinado com HMAC-SHA256. Validade: 24h por padrão. */
    private String token;

    /**
     * Role do usuário — usado pelo frontend para RBAC local (sidebar, rotas protegidas).
     * Formato: {@code "ROLE_ADMIN"}, {@code "ROLE_SUPERVISOR"}, etc.
     * A autorização real é sempre verificada pelo backend a cada requisição.
     */
    private String role;

    /** UUID do usuário autenticado — para audit logs e lookups futuros. */
    private UUID userId;

    /** UUID da empresa (tenant) — para o frontend filtrar/exibir dados corretos. */
    private UUID tenantId;

    /** Nome da empresa — para exibição na UI (ex: cabeçalho do sidebar). */
    private String companyName;

    /** Nome de exibição do usuário — para o avatar/header da UI. */
    private String userName;
}
