package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentChatItemDto {
    private Integer conversationId;
    private String psychologistName;
    private String psychologistEmail;
    private Boolean active;
    private String deleteRequestStatus;
    private boolean pendingDeleteRequest;
}