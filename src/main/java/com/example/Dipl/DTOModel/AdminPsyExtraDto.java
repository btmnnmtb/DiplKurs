package com.example.Dipl.DTOModel;

import java.math.BigDecimal;
import java.util.List;

public record AdminPsyExtraDto(
        BigDecimal workExperience,
        Integer educationId,
        String educationName,
        List<DocItem> docs
) {
    public record DocItem(
            Integer id,
            String typeName,
            Integer fileId,
            String fileUrl
    ) {}
}
