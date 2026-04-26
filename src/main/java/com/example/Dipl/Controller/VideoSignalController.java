package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.VideoSignalMessage;
import com.example.Dipl.service.VideoAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class VideoSignalController {

    private final SimpMessagingTemplate messagingTemplate;
    private final VideoAccessService videoAccessService;

    @MessageMapping("/video.signal")
    public void handleSignal(VideoSignalMessage message, Principal principal) {
        if (principal == null) {
            return;
        }

        Integer registrationId = parseRegistrationId(message.getRoomId());
        videoAccessService.getAllowedRegistration(registrationId, principal.getName());

        messagingTemplate.convertAndSend("/topic/video/" + message.getRoomId(), message);
    }

    private Integer parseRegistrationId(String roomId) {
        if (roomId == null || !roomId.startsWith("video-")) {
            throw new IllegalArgumentException("Некорректный roomId");
        }
        return Integer.parseInt(roomId.substring("video-".length()));
    }
}