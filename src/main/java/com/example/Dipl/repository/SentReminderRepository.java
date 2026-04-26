package com.example.Dipl.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SentReminderRepository {
    private final JdbcTemplate jdbc;

    public boolean tryMarkSent(long registrationId, String reminderType) {
        int updated = jdbc.update("""
            insert into sent_reminders(registration_id, reminder_type)
            values (?, ?)
            on conflict do nothing
        """, registrationId, reminderType);
        return updated == 1;
    }
}