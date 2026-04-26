package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailOnlyDto {

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    private String email;
}