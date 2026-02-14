package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateProfileDto(

        @Size(min = 1, max = 30)
        String name,

        @Size(min = 1, max = 30)
        String surname,

        @Size(max = 40)
        String midlename,

        @Min(1) @Max(120)
        Integer age,

        @Pattern(regexp = "^[+0-9()\\-\\s]{5,25}$")
        String phone,

        Integer educationId,


        @DecimalMin(value = "0.0", inclusive = true)
        @DecimalMax(value = "99.9", inclusive = true)
        BigDecimal workExperience

) {}
