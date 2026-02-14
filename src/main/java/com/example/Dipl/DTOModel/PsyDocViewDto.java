package com.example.Dipl.DTOModel;

public record PsyDocViewDto(
        Integer docId,
        Integer fileId,
        String docTypeName,
        java.time.LocalDateTime uploadedAt
) {}
