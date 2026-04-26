package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRegistrationConfirmDto {

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    private String email;

    @NotBlank(message = "Введите код")
    @Pattern(regexp = "^\\d{6}$", message = "Код должен состоять из 6 цифр")
    private String code;
}