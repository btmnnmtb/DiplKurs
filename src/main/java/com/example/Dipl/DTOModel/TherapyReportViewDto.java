package com.example.Dipl.DTOModel;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TherapyReportViewDto {
    private Integer emotionalStateBefore;
    private Integer emotionalStateAfter;
    private String sessionNotes;
    private String recommendations;
    private Boolean followUpNeeded;
    private LocalDateTime createdAt;
}