package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AdminUpdateUserDto(
        @NotNull Integer userId,

        @Size(min = 1, max = 30) String name,
        @Size(min = 1, max = 30) String surname,
        @Size(max = 40) String midlename,

        @Min(1) @Max(120) Integer age,

        @Pattern(regexp = "^[+0-9()\\-\\s]{5,25}$")
        String phone,

        @NotNull Integer userStatusId,
        Integer educationId,             // для психолога
        @DecimalMin(value = "0.0") @DecimalMax(value = "99.9")
        BigDecimal workExperience        // для психолога
) {}
