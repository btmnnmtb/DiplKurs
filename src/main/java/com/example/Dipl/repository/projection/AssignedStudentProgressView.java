package com.example.Dipl.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AssignedStudentProgressView {
    Integer getStudentId();
    String getStudentName();
    LocalDateTime getAssignedAt();
    Integer getAttemptId();
    LocalDateTime getStartedAt();
    LocalDateTime getFinishedAt();
    BigDecimal getTotalScore();
}