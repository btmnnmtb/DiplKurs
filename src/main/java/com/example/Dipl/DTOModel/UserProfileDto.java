package com.example.Dipl.DTOModel;

public record UserProfileDto(
        Integer id,
        String name,
        String surname,
        String midlename,
        Integer age,
        String phone,
        String email,
        String avatarUrl
) {}
