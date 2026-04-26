package com.example.Dipl.DTOModel;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateTestFormDto {

    @NotBlank(message = "Название теста обязательно")
    @Size(max = 200, message = "Название до 200 символов")
    private String title;

    @Size(max = 2000, message = "Описание до 2000 символов")
    private String description;

    @NotBlank(message = "Выберите доступность")
    private String visibility; // PUBLIC / ASSIGNED
    private List<String> emails;}