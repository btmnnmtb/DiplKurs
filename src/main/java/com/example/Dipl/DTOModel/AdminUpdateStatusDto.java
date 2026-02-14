package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.NotNull;

public record AdminUpdateStatusDto(
        @NotNull Integer userId,
        @NotNull Integer userStatusId
) {}
