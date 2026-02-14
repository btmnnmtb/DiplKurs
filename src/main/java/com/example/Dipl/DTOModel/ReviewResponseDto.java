package com.example.Dipl.DTOModel;

public record ReviewResponseDto(
        Integer id,
        String authorName,
        Integer rating,
        String userComment,
        boolean canDelete
) {}