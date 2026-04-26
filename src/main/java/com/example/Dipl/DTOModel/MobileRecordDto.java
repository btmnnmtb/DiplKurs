package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MobileRecordDto {
    private Integer id;
    private String psychologistName;
    private String psychologistAvatarUrl;
    private String statusName;
    private String startLabel;
    private String locationName;
    private Integer durationMinutes;
    private boolean closed;
    private boolean finished;
    private boolean canReschedule;
    private boolean canCancel;
    private boolean canStartChat;
    private boolean canStartVideo;
}