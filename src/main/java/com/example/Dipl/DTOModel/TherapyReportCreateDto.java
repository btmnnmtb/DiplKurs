package com.example.Dipl.DTOModel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TherapyReportCreateDto {
    private Integer emotionalStateBefore;
    private Integer emotionalStateAfter;
    private String sessionNotes;
    private String recommendations;
    private Boolean followUpNeeded;
}