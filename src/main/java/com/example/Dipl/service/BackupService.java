package com.example.Dipl.service;

import com.example.Dipl.Config.BackupProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BackupService {

    private final BackupProperties backupProperties;

    public String createBackup() {
        Path backupDir = Paths.get(backupProperties.getDir());

        try {
            Files.createDirectories(backupDir);

            File pgDumpFile = new File(backupProperties.getPgDumpPath());
            if (!pgDumpFile.exists()) {
                throw new RuntimeException("pg_dump не найден: " + pgDumpFile.getAbsolutePath());
            }

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

            String fileName = "backup_" + timestamp + ".sql";
            Path backupFile = backupDir.resolve(fileName);

            List<String> command = new ArrayList<>();
            command.add(pgDumpFile.getAbsolutePath());
            command.add("-h");
            command.add(backupProperties.getDbHost());
            command.add("-p");
            command.add(String.valueOf(backupProperties.getDbPort()));
            command.add("-U");
            command.add(backupProperties.getDbUser());
            command.add("-d");
            command.add(backupProperties.getDbName());

            // Plain SQL
            command.add("-F");
            command.add("p");

            // Чтобы бэкап умел удалять старые объекты при восстановлении
            command.add("--clean");
            command.add("--if-exists");

            // Чтобы не было проблем с владельцами/правами
            command.add("--no-owner");
            command.add("--no-privileges");

            command.add("-f");
            command.add(backupFile.toAbsolutePath().toString());

            ProcessResult result = runCommand(command, Map.of("PGPASSWORD", backupProperties.getDbPassword()));

            if (result.exitCode() != 0) {
                throw new RuntimeException("Ошибка при создании бэкапа: " + result.output());
            }

            return backupFile.toAbsolutePath().toString();

        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать папку для бэкапов: " + e.getMessage(), e);
        }
    }

    public void restoreBackup(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Файл бэкапа не выбран");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".sql")) {
            throw new RuntimeException("Можно загружать только .sql файл");
        }

        File psqlFile = new File(backupProperties.getPsqlPath());
        if (!psqlFile.exists()) {
            throw new RuntimeException("psql не найден: " + psqlFile.getAbsolutePath());
        }

        try {
            Path tempDir = Paths.get(backupProperties.getDir(), "restore-temp");
            Files.createDirectories(tempDir);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

            Path tempSqlFile = tempDir.resolve("restore_" + timestamp + ".sql");
            file.transferTo(tempSqlFile.toFile());

            List<String> command = new ArrayList<>();
            command.add(psqlFile.getAbsolutePath());
            command.add("-h");
            command.add(backupProperties.getDbHost());
            command.add("-p");
            command.add(String.valueOf(backupProperties.getDbPort()));
            command.add("-U");
            command.add(backupProperties.getDbUser());
            command.add("-d");
            command.add(backupProperties.getDbName());

            // Если внутри .sql есть ошибка — psql сразу завершится с ошибкой
            command.add("-v");
            command.add("ON_ERROR_STOP=1");

            // Восстановление одним блоком: если ошибка — откатится всё
            command.add("--single-transaction");

            // Главное отличие: сначала полностью очищаем схему public
            command.add("-c");
            command.add("DROP SCHEMA IF EXISTS public CASCADE;");

            command.add("-c");
            command.add("CREATE SCHEMA public;");

            command.add("-c");
            command.add("GRANT ALL ON SCHEMA public TO " + backupProperties.getDbUser() + ";");

            command.add("-f");
            command.add(tempSqlFile.toAbsolutePath().toString());

            ProcessResult result = runCommand(command, Map.of("PGPASSWORD", backupProperties.getDbPassword()));

            Files.deleteIfExists(tempSqlFile);

            if (result.exitCode() != 0) {
                throw new RuntimeException("Ошибка восстановления БД: " + result.output());
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка работы с файлом восстановления: " + e.getMessage(), e);
        }
    }

    private ProcessResult runCommand(List<String> command, Map<String, String> env) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);

            if (env != null) {
                processBuilder.environment().putAll(env);
            }

            Process process = processBuilder.start();

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            process.getInputStream().transferTo(output);

            int exitCode = process.waitFor();

            return new ProcessResult(
                    exitCode,
                    output.toString(StandardCharsets.UTF_8)
            );

        } catch (IOException e) {
            throw new RuntimeException("Не удалось запустить pg_dump/psql: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Процесс был прерван", e);
        }
    }

    private record ProcessResult(int exitCode, String output) {
    }
}