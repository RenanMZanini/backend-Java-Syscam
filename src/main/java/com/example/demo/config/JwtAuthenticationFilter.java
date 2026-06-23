package com.example.demo.config;

import com.example.demo.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtService jwtService;

@Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String username = null;

        // 1. Tenta pegar o token do cabeçalho Authorization (Padrão Bearer)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
        }
        // ATENÇÃO DE SEGURANÇA: Aceitar token via query parameter expõe o JWT em
        // logs de acesso, histórico do navegador e referrer headers.
        // Isso é necessário para o player de vídeo HTML5, que não suporta
        // cabeçalhos Authorization customizados em <video src="...">.
        // TODO: Em produção, considerar tokens temporários de uso único para streaming.
        else if (request.getParameter("token") != null) {
            jwt = request.getParameter("token");
        }

        // Se não achou token em lugar nenhum, deixa o Spring Security bloquear
        if (jwt == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            username = jwtService.extractUsername(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtService.isTokenValid(jwt, username)) {
                    // Extrair a role e o tenantId dos claims do JWT
                    io.jsonwebtoken.Claims claims = jwtService.extractAllClaims(jwt);
                    String role = claims.get("role", String.class);
                    String tenantIdStr = claims.get("tenantId", String.class);

                    // Criar UserDetails COM a role correta
                    List<SimpleGrantedAuthority> authorities = List.of(
                            new SimpleGrantedAuthority(role != null ? role : "ROLE_OPERATOR")
                    );
                    UserDetails userDetails = new User(username, "", authorities);

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities()
                    );

                    // Armazenar o tenantId no "details" para os controllers acessarem
                    if (tenantIdStr != null) {
                        authToken.setDetails(UUID.fromString(tenantIdStr));
                    }

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            log.warn("Erro ao validar token JWT: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}