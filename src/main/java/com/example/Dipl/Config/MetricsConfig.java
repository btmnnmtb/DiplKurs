package com.example.Dipl.Config;

import com.example.Dipl.metrics.ProjectMetricsRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    public MetricsConfig(MeterRegistry registry, ProjectMetricsRepository repo) {

        Gauge.builder("project_active_users", repo, ProjectMetricsRepository::activeUsers)
                .description("Active users count")
                .register(registry);

        Gauge.builder("project_free_slots", repo, ProjectMetricsRepository::freeSlots)
                .description("Free schedule slots count")
                .register(registry);

        Gauge.builder("project_complaints", repo, ProjectMetricsRepository::complaintsTotal)
                .description("Complaints total count")
                .register(registry);
    }
}
