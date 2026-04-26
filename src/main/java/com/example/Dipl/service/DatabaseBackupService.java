package com.example.Dipl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DatabaseBackupService {

    private final DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    @Value("${app.backup.pg-dump-path:pg_dump}")
    private String pgDumpPath;

    @Value("${app.backup.psql-path:psql}")
    private String psqlPath;

    @Value("${app.backup.dir:backups}")
    private String backupDir;

    public BackupFile createBackup() {
        DbInfo db = parseDbInfo(datasourceUrl);

        String fileName = "backup_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) +
                ".sql";

        try {
            Files.createDirectories(Path.of(backupDir));

            Path backupPath = Path.of(backupDir, fileName);

            List<String> command = new ArrayList<>();
            command.add(pgDumpPath);
            command.add("-h");
            command.add(db.host());
            command.add("-p");
            command.add(String.valueOf(db.port()));
            command.add("-U");
            command.add(datasourceUsername);
            command.add("-d");
            command.add(db.database());
            command.add("--clean");
            command.add("--if-exists");
            command.add("--no-owner");
            command.add("--no-privileges");
            command.add("-f");
            command.add(backupPath.toAbsolutePath().toString());

            ProcessResult result = runCommand(command, Map.of("PGPASSWORD", datasourcePassword));

            if (result.exitCode() != 0) {
                throw new RuntimeException("Не удалось создать бэкап: " + result.output());
            }

            byte[] bytes = Files.readAllBytes(backupPath);
            return new BackupFile(fileName, bytes);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка работы с файлом бэкапа: " + e.getMessage(), e);
        }
    }

    public void restoreBackup(MultipartFile backupFile) {
        if (backupFile == null || backupFile.isEmpty()) {
            throw new RuntimeException("Файл бэкапа не выбран");
        }

        String originalName = backupFile.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".sql")) {
            throw new RuntimeException("Можно загрузить только файл .sql");
        }

        DbInfo db = parseDbInfo(datasourceUrl);

        try {
            Files.createDirectories(Path.of(backupDir));

            Path tempFile = Files.createTempFile(Path.of(backupDir), "restore_", ".sql");
            backupFile.transferTo(tempFile);

            terminateOtherConnections(db.database());

            List<String> command = new ArrayList<>();
            command.add(psqlPath);
            command.add("-h");
            command.add(db.host());
            command.add("-p");
            command.add(String.valueOf(db.port()));
            command.add("-U");
            command.add(datasourceUsername);
            command.add("-d");
            command.add(db.database());
            command.add("-v");
            command.add("ON_ERROR_STOP=1");
            command.add("-f");
            command.add(tempFile.toAbsolutePath().toString());

            ProcessResult result = runCommand(command, Map.of("PGPASSWORD", datasourcePassword));

            Files.deleteIfExists(tempFile);

            if (result.exitCode() != 0) {
                throw new RuntimeException("Не удалось восстановить базу: " + result.output());
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла бэкапа: " + e.getMessage(), e);
        }
    }

    private void terminateOtherConnections(String databaseName) {
        try (Connection connection = dataSource.getConnection();
             var statement = connection.prepareStatement("""
                     select pg_terminate_backend(pid)
                     from pg_stat_activity
                     where datname = ?
                       and pid <> pg_backend_pid()
                     """)) {

            statement.setString(1, databaseName);
            statement.execute();

        } catch (SQLException e) {
            // Не останавливаем восстановление: на некоторых хостингах нет прав на pg_terminate_backend.
            System.out.println("Не удалось завершить другие подключения: " + e.getMessage());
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
            throw new RuntimeException(
                    "Не удалось запустить команду. Проверь путь к pg_dump/psql. Ошибка: " + e.getMessage(),
                    e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Операция была прервана", e);
        }
    }

    private DbInfo parseDbInfo(String jdbcUrl) {
        try {
            String normalized = jdbcUrl.replace("jdbc:", "");
            URI uri = URI.create(normalized);

            String host = uri.getHost();
            int port = uri.getPort() == -1 ? 5432 : uri.getPort();

            String path = uri.getPath();
            String database = path != null && path.startsWith("/")
                    ? path.substring(1)
                    : path;

            if (host == null || database == null || database.isBlank()) {
                throw new IllegalArgumentException("Не удалось определить host/database из URL");
            }

            return new DbInfo(host, port, database);

        } catch (Exception e) {
            throw new RuntimeException("Некорректный spring.datasource.url: " + jdbcUrl, e);
        }
    }

    public record BackupFile(String fileName, byte[] content) {
    }

    private record DbInfo(String host, int port, String database) {
    }

    private record ProcessResult(int exitCode, String output) {
    }
}