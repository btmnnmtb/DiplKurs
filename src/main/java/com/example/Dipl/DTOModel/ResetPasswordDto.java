package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordDto {

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    private String email;

    @NotBlank(message = "Введите код")
    @Size(max = 10, message = "Код слишком длинный")
    private String code;

    @NotBlank(message = "Введите новый пароль")
    @Size(min = 6, max = 72, message = "Пароль должен содержать от 6 до 72 символов")
    private String newPassword;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;
}