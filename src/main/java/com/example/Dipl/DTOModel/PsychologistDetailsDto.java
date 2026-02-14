package com.example.Dipl.DTOModel;

import java.math.BigDecimal;
import java.util.List;

public record PsychologistDetailsDto(
        Integer id,
        String fullName,
        Integer age,
        String email,
        String phone,
        String avatarUrl,
        BigDecimal workExperience,
        String educationName,
        List<PsyDocDto> docs
) {
    public record PsyDocDto(Integer id, String typeName, String fileUrl) {}
}
