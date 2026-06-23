package com.example.demo.controller;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.LoginRequestDTO;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    @PostMapping("/login")
    @Transactional // A transação fica aberta durante todo este método
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        
        // Busca o usuário
        Optional<User> userOpt = userRepo.findByEmailAndActiveTrue(request.getEmail());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Verifica senha
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                
                String token = jwtService.generateToken(user);
                
                // Extrai dados da empresa AQUI, dentro da transação
                UUID tenantId = (user.getCompany() != null) ? user.getCompany().getId() : null;
                String companyName = (user.getCompany() != null) ? user.getCompany().getName() : null;

                AuthResponseDTO response = new AuthResponseDTO(
                        token,
                        user.getRole() != null ? user.getRole().name() : "ROLE_USER",
                        user.getId(),
                        tenantId,
                        companyName,
                        user.getName()
                );
                return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "E-mail ou senha inválidos"));
    }
}