package com.example.Dipl.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProjectDbMetrics {

    private final JdbcTemplate jdbcTemplate;
    private final MeterRegistry meterRegistry;

    private volatile double psychologistsTotal = 0;

    public ProjectDbMetrics(JdbcTemplate jdbcTemplate,
                            MeterRegistry meterRegistry) {
        this.jdbcTemplate = jdbcTemplate;
        this.meterRegistry = meterRegistry;
    }

    @PostConstruct
    public void init() {

        Gauge.builder("project_psychologists_total", () -> psychologistsTotal)
                .description("Total psychologists in system")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelay = 10000)
    public void refreshMetrics() {

        psychologistsTotal = queryDoubleSafe(
                "select total_psychologists from v_psychologists_count"
        );
    }

    private double queryDoubleSafe(String sql) {
        try {
            Double val = jdbcTemplate.queryForObject(sql, Double.class);
            return val == null ? 0 : val;
        } catch (Exception e) {
            return 0;
        }
    }
}
