package com.example.Dipl.repository;

import com.example.Dipl.DTOModel.ReminderCandidate;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;


@Repository
@RequiredArgsConstructor
public class ReminderQueryRepository {

    private final JdbcTemplate jdbc;

    public List<ReminderCandidate> findFor1HoursWindow() {
        return jdbc.query("""
        select r.id_registration as registration_id,
               u.email as email,
               s.start_at as start_at
        from registrations r
        join schedule_slots s on s.id_slot = r.slot_id
        join users u on u.id_users = r.student_user_id
        where s.start_at between (now() + interval '58 minutes')
                           and (now() + interval '62 minutes')
    """, (rs, i) -> new ReminderCandidate(
                rs.getLong("registration_id"),
                rs.getString("email"),
                rs.getObject("start_at", OffsetDateTime.class)
        ));
    }
}