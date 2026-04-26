package com.example.Dipl.DTOModel;

public record MobileChatStartDto(
        Integer conversationId,
        Integer slotId,
        String psychologistName,
        String psychologistAvatarUrl
) {
}