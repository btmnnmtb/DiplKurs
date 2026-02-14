package com.example.Dipl.DTOModel;

public record CreateReviewDto(
        Integer psyUserId,
        Integer rating,
        String userComment
) {}
