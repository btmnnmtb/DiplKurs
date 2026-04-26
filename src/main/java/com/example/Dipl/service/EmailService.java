package com.example.Dipl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendReminder(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    @Async
    public void sendAppointmentCancelled(String to, String whoCancelled, String specialistName, String dateTime) {
        String subject = "Запись отменена";
        String text = """
                Здравствуйте!

                Сообщаем, что запись была отменена.

                Кто отменил: %s
                Психолог: %s
                Время записи: %s

                С уважением,
                Система психологической поддержки
                """.formatted(whoCancelled, specialistName, dateTime);

        sendReminder(to, subject, text);
    }

    @Async
    public void sendAppointmentRescheduled(String to,
                                           String specialistName,
                                           String oldDateTime,
                                           String newDateTime) {
        String subject = "Запись перенесена";
        String text = """
                Здравствуйте!

                Сообщаем, что запись была перенесена.

                Психолог: %s
                Старое время: %s
                Новое время: %s

                С уважением,
                Система психологической поддержки
                """.formatted(specialistName, oldDateTime, newDateTime);

        sendReminder(to, subject, text);
    }

    public String formatDateTime(OffsetDateTime dateTime) {
        return dateTime
                .atZoneSameInstant(java.time.ZoneId.of("Europe/Moscow"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }
    public void sendResetCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Восстановление пароля");
        message.setText(
                "Здравствуйте!\n\n" +
                        "Вы запросили смену пароля.\n" +
                        "Ваш код подтверждения: " + code + "\n\n" +
                        "Код действует 10 минут.\n" +
                        "Если это были не вы, просто проигнорируйте это письмо."
        );

        mailSender.send(message);
    }
    public void sendStudentRegistrationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Подтверждение регистрации");
        message.setText(
                "Здравствуйте!\n\n" +
                        "Для завершения регистрации введите код подтверждения:\n" +
                        code + "\n\n" +
                        "Код действует 10 минут.\n" +
                        "Если это были не вы, просто проигнорируйте это письмо."
        );

        mailSender.send(message);
    }
}