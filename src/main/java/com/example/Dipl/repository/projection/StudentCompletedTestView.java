package com.example.Dipl.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface StudentCompletedTestView {
    Integer getTestId();
    Integer getAttemptId();
    String getTestTitle();
    LocalDateTime getFinishedAt();
    BigDecimal getTotalScore();
}