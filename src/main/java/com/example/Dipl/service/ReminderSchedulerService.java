package com.example.Dipl.service;

import com.example.Dipl.repository.ReminderQueryRepository;
import com.example.Dipl.repository.SentReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ReminderSchedulerService {

    private final ReminderQueryRepository queryRepository;
    private final SentReminderRepository sentReminderRepository;
    private final EmailService emailService;
    private static final ZoneId ZONE = ZoneId.of("Europe/Moscow");
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Scheduled(fixedDelay = 60_000)
    public void send1hReminders() {


        for (var c : queryRepository.findFor1HoursWindow()) {

            if (!sentReminderRepository.tryMarkSent(c.registrationId(), "1H")) {
                continue;
            }
            var local = c.startAt().atZoneSameInstant(ZONE);

            String subject = "Напоминание о приёме";
            String text =
                    "Здравствуйте!\n\n" +
                            "Ваш приём начнётся через 1 час.\n" +
                            "Дата и время: " + local.format(FMT) + "\n\n" +
                            "Если вы не сможете прийти — отмените запись заранее.";
            var email = c.email();
            if (email == null || email.isBlank()) {
                continue;
            }
            emailService.sendReminder(c.email(), subject, text);
        }
    }
}