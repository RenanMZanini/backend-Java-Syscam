package com.example.demo.service;

import com.example.demo.model.Camera;
import com.example.demo.model.VideoRecord;
import com.example.demo.repository.CameraRepository;
import com.example.demo.repository.VideoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class FileScannerService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FileScannerService.class);

    @Autowired
    private VideoRecordRepository videoRepo;

    @Autowired
    private CameraRepository cameraRepo;

    @Value("${syscam.storage.root}")
    private String storageRoot;

    // Roda a cada 30 segundos
    @Scheduled(fixedRateString = "${syscam.scanner.interval-ms:30000}")
    public void scanNewVideos() {
        log.info("\n====== [ROBÔ SYSCAM] Iniciando varredura de arquivos ======");
        Path rootPath = Paths.get(storageRoot);
        log.info("[ROBÔ SYSCAM] Olhando dentro da pasta: " + rootPath.toAbsolutePath());

        if (!Files.exists(rootPath)) {
            log.error("[ROBÔ SYSCAM] ERRO CRÍTICO: A pasta raiz NÃO EXISTE no sistema!");
            return;
        }

        try (Stream<Path> subfolders = Files.list(rootPath)) {
            long folderCount = subfolders.filter(Files::isDirectory).peek(cameraFolder -> {
                String deviceIp = cameraFolder.getFileName().toString();
                log.info("[ROBÔ SYSCAM] Subpasta de IP detectada no disco: " + deviceIp);

                Optional<Camera> cameraOpt = cameraRepo.findByDeviceIp(deviceIp);
                if (cameraOpt.isPresent()) {
                    log.info("[ROBÔ SYSCAM] SUCESSO: IP correspondente encontrado no Banco de Dados!");
                    processVideoFiles(cameraFolder, cameraOpt.get());
                } else {
                    log.warn("[ROBÔ SYSCAM] AVISO: A pasta " + deviceIp
                            + " existe no disco, mas esse IP NÃO ESTÁ cadastrado na tabela 'cameras'!");
                }
            }).count();

            if (folderCount == 0) {
                log.info("[ROBÔ SYSCAM] Alerta: A pasta raiz está completamente vazia.");
            }
        } catch (IOException e) {
            log.error("[ROBÔ SYSCAM] Erro ao listar diretórios: " + e.getMessage());
        }
        log.info("====== [ROBÔ SYSCAM] Varredura finalizada ======\n");
    }

    private void processVideoFiles(Path cameraFolder, Camera camera) {
        log.info("[ROBÔ SYSCAM] Entrando na pasta de vídeos da câmera: " + camera.getName());
        try (Stream<Path> paths = Files.walk(cameraFolder)) {
            paths.filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        String absolutePath = filePath.toString();
                        String fileName = filePath.getFileName().toString();

                        if (fileName.toLowerCase().endsWith(".mp4")) {
                            log.info("[ROBÔ SYSCAM] Arquivo .mp4 elegível encontrado: " + fileName);

                            if (!videoRepo.existsByFilePath(absolutePath)) {
                                VideoRecord record = new VideoRecord();
                                record.setFileName(fileName);
                                record.setFilePath(absolutePath);
                                record.setCamera(camera);

                                // --- INÍCIO DA INTELIGÊNCIA DE EXTRAÇÃO ---
                                String exactChannel = "Câmera Principal";
                                LocalDateTime exactTime = LocalDateTime.now(); // Valor padrão

                                try {
                                    // Busca o padrão chX e a data no formato AAAAMMDDHHmmss
                                    // Exemplo capturado: ch4_principal_20260522093826_...
                                    java.util.regex.Pattern pattern = java.util.regex.Pattern
                                            .compile("(?i)ch0?(\\d+).*?_(\\d{14})");
                                    java.util.regex.Matcher matcher = pattern.matcher(fileName);

                                    if (matcher.find()) {
                                        exactChannel = "Câmera " + matcher.group(1);
                                        String dateStr = matcher.group(2); // Extrai os 14 dígitos precisos
                                        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                                                .ofPattern("yyyyMMddHHmmss");
                                        exactTime = java.time.LocalDateTime.parse(dateStr, formatter);
                                    } else if (fileName.toLowerCase().contains("vip")) {
                                        exactChannel = "VIP Intelbras";
                                    }
                                } catch (Exception e) {
                                    log.warn(
                                            "[ROBÔ SYSCAM] Não foi possível extrair metadados precisos do arquivo: "
                                                    + fileName);
                                }

                                record.setChannel(exactChannel);
                                record.setRecordingTime(exactTime);
                                // --- FIM DA INTELIGÊNCIA ---

                                videoRepo.save(record);
                                log.info(
                                        "[ROBÔ SYSCAM] >>> BANCO POPULADO: " + exactChannel + " | Data: " + exactTime);
                            }
                        }
                    });
        } catch (IOException e) {
            log.error(
                    "[ROBÔ SYSCAM] Erro ao ler arquivos da câmera " + camera.getDeviceIp() + ": " + e.getMessage());
        }
    }
}