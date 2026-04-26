package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.ChatMessageDto;
import com.example.Dipl.DTOModel.MobileChatStartDto;
import com.example.Dipl.model.Conversation;
import com.example.Dipl.model.ConversationMember;
import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ConversationRepository;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/chat")
public class MobileChatController {

    private final UsersRepository usersRepository;
    private final RegistrationRepostory registrationRepostory;
    private final ConversationRepository conversationRepository;
    private final ChatService chatService;

    @GetMapping("/start/{recordId}")
    public MobileChatStartDto startStudentChat(@PathVariable Integer recordId,
                                               Authentication auth) {

        Users student = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        Registration record = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        if (record.getStudent() == null || !record.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваша запись");
        }

        Integer conversationId = chatService.getOrCreateConversation(
                student.getId(),
                record.getSlot().getPsychologist().getId(),
                student.getId()
        );

        Conversation conversation = conversationRepository
                .findActiveConversationByIdAndMember(conversationId, student.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден"));

        Users psychologist = conversation.getMembers().stream()
                .map(ConversationMember::getUser)
                .filter(u -> u.getRole_id() != null && "Психолог".equals(u.getRole_id().getRoleName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Психолог не найден"));

        String fullName = buildFullName(psychologist);
        String avatarUrl = psychologist.getAvatarFile() != null
                ? "/api/files/" + psychologist.getAvatarFile().getId()
                : "/images/default-avatar.png";

        return new MobileChatStartDto(
                conversationId,
                record.getSlot().getId(),
                fullName,
                avatarUrl
        );
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatMessageDto> getMessages(@PathVariable Integer conversationId,
                                            Authentication auth) {
        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        return chatService.getConversationMessages(conversationId, user.getId());
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public Map<String, Object> sendMessage(@PathVariable Integer conversationId,
                                           @RequestBody Map<String, String> body,
                                           Authentication auth) {
        Users user = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        String text = body.get("messageText");
        chatService.sendMessage(conversationId, user.getId(), text);

        return Map.of("ok", true);
    }

    private String buildFullName(Users user) {
        String surname = user.getSurname() != null ? user.getSurname() : "";
        String name = user.getName() != null ? user.getName() : "";
        String midlename = user.getMidlename() != null ? user.getMidlename() : "";

        return (surname + " " + name + " " + midlename).trim().replaceAll("\\s+", " ");
    }
}