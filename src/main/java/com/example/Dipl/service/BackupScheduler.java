package com.example.Dipl.service;


import com.example.Dipl.Config.BackupProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BackupScheduler {

    private final BackupService backupService;
    private final BackupProperties backupProperties;

    @Scheduled(cron = "${backup.cron}")
    public void scheduledBackup() {
        if (!backupProperties.isEnabled()) {
            return;
        }

        try {
            String path = backupService.createBackup();
            log.info("Бэкап БД успешно создан: {}", path);
        } catch (Exception e) {
            log.error("Ошибка автоматического бэкапа БД", e);
        }
    }
}