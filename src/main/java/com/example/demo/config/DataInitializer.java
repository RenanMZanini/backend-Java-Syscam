package com.example.demo.config;

import com.example.demo.model.Camera;
import com.example.demo.model.Company;
import com.example.demo.model.User;
import com.example.demo.repository.CameraRepository;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepo, CameraRepository cameraRepo, CompanyRepository companyRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.findByEmailAndActiveTrue("admin@acme.com").isEmpty()) {
                log.info("Criando dados de teste...");

                Company acme = new Company();
                acme.setName("Acme Corp");
                acme.setSlug("acme");
                companyRepo.save(acme);

                Company beta = new Company();
                beta.setName("Beta Ltda");
                beta.setSlug("beta");
                companyRepo.save(beta);

                User superAdmin = new User();
                superAdmin.setName("Super Admin");
                superAdmin.setEmail("super@admin.com");
                superAdmin.setPassword(passwordEncoder.encode("admin123"));
                superAdmin.setRole(User.Role.ROLE_SUPER_ADMIN);
                superAdmin.setCompany(acme);
                userRepo.save(superAdmin);

                User adminAcme = new User();
                adminAcme.setName("Admin Acme");
                adminAcme.setEmail("admin@acme.com");
                adminAcme.setPassword(passwordEncoder.encode("admin123"));
                adminAcme.setRole(User.Role.ROLE_ADMIN);
                adminAcme.setCompany(acme);
                userRepo.save(adminAcme);

                User adminBeta = new User();
                adminBeta.setName("Admin Beta");
                adminBeta.setEmail("admin@beta.com");
                adminBeta.setPassword(passwordEncoder.encode("admin123"));
                adminBeta.setRole(User.Role.ROLE_ADMIN);
                adminBeta.setCompany(beta);
                userRepo.save(adminBeta);

                Camera camera = new Camera();
                camera.setName("Câmera Principal (DVR Local)");
                camera.setDeviceIp("192.168.1.25");
                camera.setUser(adminAcme);
                cameraRepo.save(camera);

                // Acme Corp Users
                User supervisorAcme = new User();
                supervisorAcme.setName("Supervisor Acme");
                supervisorAcme.setEmail("supervisor@acme.com");
                supervisorAcme.setPassword(passwordEncoder.encode("admin123"));
                supervisorAcme.setRole(User.Role.ROLE_SUPERVISOR);
                supervisorAcme.setCompany(acme);
                userRepo.save(supervisorAcme);

                User operatorAcme = new User();
                operatorAcme.setName("Operator Acme");
                operatorAcme.setEmail("operator@acme.com");
                operatorAcme.setPassword(passwordEncoder.encode("admin123"));
                operatorAcme.setRole(User.Role.ROLE_OPERATOR);
                operatorAcme.setCompany(acme);
                userRepo.save(operatorAcme);

                // Beta Ltda Users
                User supervisorBeta = new User();
                supervisorBeta.setName("Supervisor Beta");
                supervisorBeta.setEmail("supervisor@beta.com");
                supervisorBeta.setPassword(passwordEncoder.encode("admin123"));
                supervisorBeta.setRole(User.Role.ROLE_SUPERVISOR);
                supervisorBeta.setCompany(beta);
                userRepo.save(supervisorBeta);

                User operatorBeta = new User();
                operatorBeta.setName("Operator Beta");
                operatorBeta.setEmail("operator@beta.com");
                operatorBeta.setPassword(passwordEncoder.encode("admin123"));
                operatorBeta.setRole(User.Role.ROLE_OPERATOR);
                operatorBeta.setCompany(beta);
                userRepo.save(operatorBeta);

                log.info("Dados de teste criados com sucesso!");
            }
        };
    }
}