package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FormDataDto(

        @NotBlank(message = "Опишите проблему")
        @Size(max = 200, message = "Описание должно быть до 200 символов")
        String usersProblems,

        @NotBlank(message = "Укажите длительность проблемы")
        String problemDuration,

        @Min(value = 0, message = "Значение от 0 до 10")
        @Max(value = 10, message = "Значение от 0 до 10")
        Integer impactStudy,

        @Min(value = 0, message = "Значение от 0 до 10")
        @Max(value = 10, message = "Значение от 0 до 10")
        Integer impactSleep
) {
    public static FormDataDto empty() {
        return new FormDataDto("", "", 0, 0);
    }
}