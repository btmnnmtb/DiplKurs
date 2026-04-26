package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.ChatMessageDto;
import com.example.Dipl.DTOModel.TherapyReportCreateDto;
import com.example.Dipl.model.Conversation;
import com.example.Dipl.model.ConversationMember;
import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ConversationRepository;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.TestAttemptsRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.projection.StudentAttemptHeaderView;
import com.example.Dipl.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor

public class ChatController {

    private final UsersRepository usersRepository;
    private final ChatService chatService;
    private final RegistrationRepostory registrationRepostory;
    private final ConversationRepository conversationRepository;
    private final TestAttemptsRepository testAttemptsRepository;
    @GetMapping("/psy/chat/start/{recordId}")
    public String startChatForPsychologist(@PathVariable Integer recordId,
                                           Authentication auth) {

        Users psychologist = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Registration record = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Integer conversationId = chatService.getOrCreateConversation(
                record.getStudent().getId(),
                psychologist.getId(),
                psychologist.getId()
        );

        return "redirect:/psy/chat/conversations/" + conversationId;
    }
    @GetMapping("/psy/chat/conversations/{conversationId}")
    public String psychologistChatPage(@PathVariable Integer conversationId,
                                       Authentication auth,
                                       Model model) {

        Users psychologist = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Conversation conversation = conversationRepository
                .findActiveConversationByIdAndMember(conversationId, psychologist.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден"));

        Users student = conversation.getMembers().stream()
                .map(ConversationMember::getUser)
                .filter(u -> u.getRole_id() != null && "Студент".equals(u.getRole_id().getRoleName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден"));

        Registration record = registrationRepostory
                .findFirstByStudentAndSlot_PsychologistOrderBySlot_StartAtDesc(student, psychologist)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Integer slotId = record.getSlot().getId();
        long studentTestAttemptsCount = testAttemptsRepository
                .countAccessibleCompletedAttemptsForStudent(student.getId(), psychologist.getId());

        model.addAttribute("role", psychologist.getRole_id() != null ? psychologist.getRole_id().getRoleName() : null);
        model.addAttribute("username", psychologist.getName());
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("currentUser", psychologist);
        model.addAttribute("psychologist", psychologist);
        model.addAttribute("student", student);
        model.addAttribute("psychologistAvatarUrl", avatarUrl(psychologist));
        model.addAttribute("slotId", slotId);
        model.addAttribute("studentTestAttemptsCount", studentTestAttemptsCount);

        return "chat";
    }
    @GetMapping("/student/chat/start/{recordId}")
    public String startChatForStudent(@PathVariable Integer recordId,
                                      Authentication auth) {

        Users student = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Registration record = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Integer conversationId = chatService.getOrCreateConversation(
                student.getId(),
                record.getSlot().getPsychologist().getId(),
                student.getId()
        );

        return "redirect:/student/chat/conversations/" + conversationId;
    }
    @GetMapping("/student/chat/conversations/{conversationId}")
    public String studentChatPage(@PathVariable Integer conversationId,
                                  Authentication auth,
                                  Model model) {

        Users student = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Conversation conversation = conversationRepository
                .findActiveConversationByIdAndMember(conversationId, student.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден"));

        Users psychologist = conversation.getMembers().stream()
                .map(ConversationMember::getUser)
                .filter(u -> u.getRole_id() != null && "Психолог".equals(u.getRole_id().getRoleName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Психолог не найден"));

        Registration record = registrationRepostory
                .findFirstByStudentAndSlot_PsychologistOrderBySlot_StartAtDesc(student, psychologist)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Integer slotId = record.getSlot().getId();

        model.addAttribute("roles", student.getRole_id() != null ? student.getRole_id().getRoleName() : null);
        model.addAttribute("username", student.getName());
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("currentUser", student);
        model.addAttribute("psychologist", psychologist);
        model.addAttribute("avatarUrl", avatarUrl(student));
        model.addAttribute("student", student);
        model.addAttribute("slotId", slotId);
        return "ChatStudent";
    }

    @GetMapping("/chat/api/conversations/{conversationId}/messages")
    @ResponseBody
    public List<ChatMessageDto> getMessages(@PathVariable Integer conversationId,
                                            Authentication auth) {
        Users user = usersRepository.findByEmail(auth.getName()).orElseThrow();
        return chatService.getConversationMessages(conversationId, user.getId());
    }

    @PostMapping("/chat/api/conversations/{conversationId}/messages")
    @ResponseBody
    public Map<String, Object> sendMessage(@PathVariable Integer conversationId,
                                           @RequestBody Map<String, String> body,
                                           Authentication auth) {
        Users user = usersRepository.findByEmail(auth.getName()).orElseThrow();

        String text = body.get("messageText");
        chatService.sendMessage(conversationId, user.getId(), text);

        return Map.of("ok", true);
    }

    @GetMapping("/start/{recordId}")
    public String startChat(@PathVariable Integer recordId,
                            Authentication auth) {
        Users user = usersRepository.findByEmail(auth.getName()).orElseThrow();

        Integer conversationId = chatService.getOrCreateConversationByRecord(recordId, user.getId());

        return "redirect:/psy/chat/conversations/" + conversationId;
    }

    @PostMapping("/api/conversations/{conversationId}/end/{slotId}")
    @ResponseBody
    public Map<String, Object> endChat(@PathVariable Integer conversationId,
                                       @PathVariable Integer slotId,
                                       Authentication auth) {
        chatService.endChat(conversationId, slotId, auth.getName());
        return Map.of("ok", true);
    }
    @PostMapping("/api/conversations/{conversationId}/report/{slotId}")
    @ResponseBody
    public ResponseEntity<?> saveTherapyReport(@PathVariable Integer conversationId,
                                               @PathVariable Integer slotId,
                                               @RequestBody TherapyReportCreateDto dto,
                                               Authentication auth) {
        chatService.saveTherapyReport(conversationId, slotId, auth.getName(), dto);
        return ResponseEntity.ok(Map.of("ok", true));
    }
    @GetMapping("/student/chats")
    public String studentChatsPage(Authentication auth, Model model) {
        Users student = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        String avatarUrl = student.getAvatarFile() != null
                ? "/api/files/" + student.getAvatarFile().getId()
                : "/images/default-avatar.png";

        model.addAttribute("roles", student.getRole_id() != null ? student.getRole_id().getRoleName() : null);
        model.addAttribute("username", student.getName());
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("chats", chatService.getStudentChats(auth.getName()));

        return "student-chats";
    }

    @PostMapping("/student/chats/{conversationId}/delete-request")
    public String requestDeleteChat(@PathVariable Integer conversationId,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        try {
            chatService.deleteChat(auth.getName(), conversationId);
            redirectAttributes.addFlashAttribute("okMessage", "Заявка на удаление чата отправлена.");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getReason());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Не удалось отправить заявку на удаление.");
        }

        return "redirect:/student/chats";
    }
    @GetMapping("/psy/api/students/{studentId}/test-attempts")
    @ResponseBody
    public ResponseEntity<?> getStudentCompletedTestAttempts(@PathVariable Integer studentId,
                                                             Authentication auth) {
        Users psychologist = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        if (psychologist.getRole_id() == null
                || !"Психолог".equals(psychologist.getRole_id().getRoleName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ разрешён только психологу");
        }

        return ResponseEntity.ok(
                testAttemptsRepository.findAccessibleCompletedAttemptsForStudent(studentId, psychologist.getId())
        );
    }

    @GetMapping("/psy/api/students/{studentId}/test-attempts/{attemptId}/answers")
    @ResponseBody
    public ResponseEntity<?> getStudentAttemptAnswers(@PathVariable Integer studentId,
                                                      @PathVariable Integer attemptId,
                                                      Authentication auth) {
        Users psychologist = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        if (psychologist.getRole_id() == null
                || !"Психолог".equals(psychologist.getRole_id().getRoleName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ разрешён только психологу");
        }

        StudentAttemptHeaderView attempt = testAttemptsRepository
                .findAccessibleAttemptHeader(studentId, attemptId, psychologist.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к результатам этой попытки"));

        return ResponseEntity.ok(Map.of(
                "attempt", attempt,
                "answers", testAttemptsRepository.findAttemptAnswersForView(attemptId)
        ));
    }
    private String avatarUrl(Users user) {
        if (user == null || user.getAvatarFile() == null) {
            return "/images/default-avatar.png";
        }

        return "/api/files/" + user.getAvatarFile().getId();
    }
}







