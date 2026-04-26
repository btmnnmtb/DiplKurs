package com.example.Dipl.DTOModel;

import java.math.BigDecimal;

public record PsychologistCardDto(
        Integer id,
        String fullName,
        Integer age,
        String avatarUrl,
        BigDecimal workExperience,
        String educationName,

        Integer conversationId,
        String deleteRequestStatus
) {}
