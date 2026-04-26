package com.example.Dipl.DTOModel;

public record PasswordResetConfirmRequest(
        String email,
        String code,
        String newPassword,
        String newPasswordRepeat
) {
}