package com.example.Dipl.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface StudentAttemptHeaderView {
    Integer getTestId();
    Integer getAttemptId();
    String getTestTitle();
    String getStudentName();
    LocalDateTime getStartedAt();
    LocalDateTime getFinishedAt();
    BigDecimal getTotalScore();
}