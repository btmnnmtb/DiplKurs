package com.example.Dipl.DTOModel;

public record AdminUserBaseDto(
        Integer id,
        String fullName,
        Integer age,
        String email,
        String phone,
        String roleName,
        String statusName,
        String avatarUrl
) {}