package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintCreateDto(
        @NotBlank
        @Size(max = 2000)
        String complaintText
) {}
