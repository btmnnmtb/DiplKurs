package com.example.Dipl.DTOModel;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PsychologistRegisterRequest extends StudentRegisterRequest {

    @Min(0) @Max(60)
    private Integer workExperience;

    @NotNull(message = "Выберите образование")
    private Integer educationId;

    @NotEmpty(message="Выберите хотя бы одну локацию")
    private List<Integer> locationIds;

    @NotEmpty(message="Добавьте хотя бы один документ")
    @Size(max = 10, message = "Максимум документов: 10")
    @Valid
    private List<PsyDocUploadDto> documents = new ArrayList<>();
}
