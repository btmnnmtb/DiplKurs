package com.example.Dipl.DTOModel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {

    private Long id;
    private Integer senderId;
    private String senderName;
    private String messageText;
    private LocalDateTime createdAt;
    private boolean mine;

}