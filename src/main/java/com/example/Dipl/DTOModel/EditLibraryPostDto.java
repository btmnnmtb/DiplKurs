package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditLibraryPostDto {

    @NotBlank(message = "Заголовок обязателен")
    @Size(max = 120, message = "Заголовок максимум 120 символов")
    private String title;


    @Size(max = 5000, message = "Текст максимум 5000 символов")
    private String text;

    // для "Ссылка"
    @Size(max = 2048, message = "Ссылка слишком длинная")
    private String url;


    private String contentType;

}
