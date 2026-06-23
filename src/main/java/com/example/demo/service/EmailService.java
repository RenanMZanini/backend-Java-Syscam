package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void send2FaCode(String toEmail, String code) {
        String subject = "Seu código de acesso SysCam";
        String body = "Seu código de autenticação é: " + code + "\nEste código expira em 5 minutos.";
        if (mailSender != null && mailUsername != null && !mailUsername.isEmpty()) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(mailUsername);
                message.setTo(toEmail);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);
                log.info("E-mail 2FA enviado para: " + toEmail);
            } catch (Exception e) {
                log.error("Erro ao enviar e-mail: " + e.getMessage());
            }
        } else {
            log.info("LOG 2FA (Sem SMTP configurado): Código para " + toEmail + " -> " + code);
        }
    }
}