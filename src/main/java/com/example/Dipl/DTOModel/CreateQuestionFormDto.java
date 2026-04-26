package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateQuestionFormDto {
    @NotBlank(message="Текст вопроса обязателен")
    private String text;

    @NotBlank(message="Выберите тип вопроса")
    private String typeName; // "Один вариант ответа" / "Свой ответ" / "Числовой ответ"

    @NotNull(message="Позиция обязательна")
    @Min(value=1, message="Позиция от 1")
    private Integer position;
}