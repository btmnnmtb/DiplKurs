package com.example.Dipl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
@Service
@RequiredArgsConstructor
public class AlertmanagerNotifier {

    private final RestTemplate restTemplate;

    private final String alertmanagerUrl = "http://localhost:9093/api/v2/alerts";

    public void sendAppointmentReminder(long registrationId, String message) {

        Map<String, Object> alert = Map.of(
                "labels", Map.of(
                        "alertname", "AppointmentReminder",
                        "severity", "info",
                        "registration_id", String.valueOf(registrationId)
                ),
                "annotations", Map.of(
                        "summary", "Напоминание о приёме",
                        "description", message
                ),
                "startsAt", OffsetDateTime.now().toString(),
                "endsAt", OffsetDateTime.now().plusMinutes(5).toString()
        );

        restTemplate.postForEntity(
                alertmanagerUrl,
                List.of(alert),
                Void.class
        );
    }
}