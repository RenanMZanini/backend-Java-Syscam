package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import com.example.demo.exception.ResourceNotFoundException; // IMPORTANTE: Importa a exceção correta para o 404
import com.example.demo.mapper.UserMapper;
import com.example.demo.model.Company;
import com.example.demo.model.User;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepo;
    private final CompanyRepository companyRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepo,
                          CompanyRepository companyRepo,
                          UserMapper userMapper,
                          PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.companyRepo = companyRepo;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        
        List<User> users;
        if (isSuperAdmin) {
            users = userRepo.findAll().stream()
                    .filter(User::isActive)
                    .collect(Collectors.toList());
        } else {
            UUID tenantId = (UUID) auth.getDetails();
            users = userRepo.findAllByCompanyIdAndActiveTrue(tenantId);
        }
        
        List<UserDTO> dtoList = users.stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    // A ROTA QUE FALTAVA: Necessária para testar o Erro 404 exigido pelo professor
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable UUID id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @Data
    public static class CreateUserRequest {
        @NotBlank
        public String name;
        @NotBlank @Email
        public String email;
        @NotBlank
        public String password;

        public String role;
        public UUID companyId;
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        if (userRepo.findByEmailAndActiveTrue(request.email).isPresent()) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        
        Company company;
        if (isSuperAdmin && request.companyId != null) {
            company = companyRepo.findById(request.companyId)
                    .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));
        } else {
            UUID tenantId = (UUID) auth.getDetails();
            company = companyRepo.findById(tenantId)
                    .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));
        }
        
        User.Role role = User.Role.ROLE_OPERATOR;
        if (request.role != null) {
            try {
                role = User.Role.valueOf(request.role);
            } catch (Exception e) {
                // Role inválida - mantém o default
            }
        }
        
        User user = new User();
        user.setName(request.name);
        user.setEmail(request.email);
        user.setPassword(passwordEncoder.encode(request.password));
        user.setRole(role);
        user.setCompany(company);
        user.setActive(true);
        userRepo.save(user);
        
        return ResponseEntity.status(201).body(userMapper.toDto(user)); // Retorna 201 Created (Exigência da disciplina)
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        // Alterado para ResourceNotFoundException para dar o status 404 correto
        User user = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        
        if (user.getEmail().equals("admin@acme.com")) {
            throw new IllegalArgumentException("Não é permitido deletar este usuário");
        }
        
        user.setActive(false);
        userRepo.save(user);
        return ResponseEntity.noContent().build(); // Retorna 204 No Content para deleção bem-sucedida
    }

    @Data
    public static class UpdateUserRequest {
        public String name;
        public String email;
        public String password;
        public String role;
        public UUID companyId;
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable UUID id, @RequestBody UpdateUserRequest request) {
        // Alterado para ResourceNotFoundException
        User user = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        
        if (request.email != null && !request.email.equals(user.getEmail())) {
            if (userRepo.findByEmailAndActiveTrue(request.email).isPresent()) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
            user.setEmail(request.email);
        }
        
        if (request.name != null) user.setName(request.name);
        if (request.password != null && !request.password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.password));
        }
        if (request.role != null) {
            try {
                user.setRole(User.Role.valueOf(request.role));
            } catch (Exception e) {}
        }
        if (request.companyId != null) {
            Company company = companyRepo.findById(request.companyId)
                    .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));
            user.setCompany(company);
        }
        
        userRepo.save(user);
        return ResponseEntity.ok(userMapper.toDto(user));
    }
}