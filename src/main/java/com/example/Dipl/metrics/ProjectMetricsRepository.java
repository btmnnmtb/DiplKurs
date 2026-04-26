package com.example.Dipl.metrics;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProjectMetricsRepository {

    private final JdbcTemplate jdbc;

    public ProjectMetricsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // 1) Активные пользователи
    public double activeUsers() {
        Double v = jdbc.queryForObject("""
            select count(*)::float
            from users u
            join users_status s on s.id_status_users = u.user_status_id
            where s.status_users_name = 'Активный'
        """, Double.class);
        return v == null ? 0.0 : v;
    }

    public double freeSlots() {
        Double v = jdbc.queryForObject("select free_slots::float from v_free_slots", Double.class);
        return v == null ? 0.0 : v;
    }

    public double complaintsTotal() {
        Double v = jdbc.queryForObject("select count(*)::float from complaints", Double.class);
        return v == null ? 0.0 : v;
    }

}
