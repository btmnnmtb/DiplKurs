package com.example.Dipl.DTOModel;

import java.time.OffsetDateTime;

public record LogRowDto(
        Integer id,
        String message,
        String actionName,
        String userEmail,
        OffsetDateTime createdAt
) {}