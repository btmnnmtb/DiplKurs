package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOptionFormDto {
    @NotBlank(message="Текст варианта обязателен")
    private String text;

    @NotNull(message="Позиция обязательна")
    @Min(value=1, message="Позиция от 1")
    private Integer position;
}