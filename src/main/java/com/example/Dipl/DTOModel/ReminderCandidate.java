package com.example.Dipl.DTOModel;

import java.time.OffsetDateTime;

public record ReminderCandidate(
        long registrationId,
        String email,
        OffsetDateTime startAt
) {}