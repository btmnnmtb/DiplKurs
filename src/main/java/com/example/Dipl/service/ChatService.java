package com.example.Dipl.service;

import com.example.Dipl.DTOModel.ChatMessageDto;
import com.example.Dipl.DTOModel.StudentChatItemDto;
import com.example.Dipl.DTOModel.TherapyReportCreateDto;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessagesRepository messagesRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository conversationMemberRepository;
    private final UsersRepository usersRepository;
    private final RegistrationRepostory registrationRepostory;
    private final StatusRegistrationRepository statusRegistrationRepository;
    private final ReportRepository reportRepository;

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getConversationMessages(Integer conversationId, Integer currentUserId) {
        checkUserInConversation(conversationId, currentUserId);

        List<Messages> messages = messagesRepository
                .findByConversation_IdAndDeletedAtIsNullOrderByCreatedAtAsc(conversationId);

        return messages.stream()
                .map(m -> new ChatMessageDto(
                        m.getId(),
                        m.getSender().getId(),
                        buildUserFio(m.getSender()),
                        m.getMessageText(),
                        m.getCreatedAt(),
                        m.getSender().getId().equals(currentUserId)
                ))
                .toList();
    }

    @Transactional
    public void sendMessage(Integer conversationId, Integer senderUserId, String text) {
        checkUserInConversation(conversationId, senderUserId);

        String normalizedText = text == null ? "" : text.trim();
        if (normalizedText.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пустое сообщение отправить нельзя");
        }

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден"));

        Users sender = usersRepository.findById(senderUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Messages message = new Messages();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setMessageText(normalizedText);
        message.setCreatedAt(LocalDateTime.now());

        messagesRepository.save(message);

        conversation.setLastMessageAt(message.getCreatedAt());
        conversationRepository.save(conversation);
    }

    @Transactional
    public Integer getOrCreateConversation(Integer firstUserId, Integer secondUserId, Integer creatorUserId) {

        if (firstUserId.equals(secondUserId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя создать чат с самим собой");
        }

        Optional<Conversation> existingConversationIds =
                conversationRepository.findConversationBetweenStudentAndPsychologist(firstUserId, secondUserId);

        if (!existingConversationIds.isEmpty()) {
            return existingConversationIds.get().getId();
        }

        Users creator = usersRepository.findById(creatorUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Users firstUser = usersRepository.findById(firstUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Первый участник не найден"));

        Users secondUser = usersRepository.findById(secondUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Второй участник не найден"));

        Conversation conversation = new Conversation();
        conversation.setCreatedBy(creator);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setLastMessageAt(LocalDateTime.now());
        conversation.setIsActive(true);

        conversation.setDeleteRequestStatus(null);
        conversation.setDeleteRequestedAt(null);
        conversation.setDeleteRequestedBy(null);
        conversation.setDeleteReviewedAt(null);
        conversation.setDeleteReviewedBy(null);

        conversation = conversationRepository.save(conversation);

        ConversationMember firstMember = new ConversationMember();
        firstMember.setId(new ConversationMemberId(conversation.getId(), firstUserId));
        firstMember.setConversation(conversation);
        firstMember.setUser(firstUser);
        firstMember.setJoinedAt(LocalDateTime.now());

        ConversationMember secondMember = new ConversationMember();
        secondMember.setId(new ConversationMemberId(conversation.getId(), secondUserId));
        secondMember.setConversation(conversation);
        secondMember.setUser(secondUser);
        secondMember.setJoinedAt(LocalDateTime.now());

        conversationMemberRepository.save(firstMember);
        conversationMemberRepository.save(secondMember);

        return conversation.getId();
    }

    private void checkUserInConversation(Integer conversationId, Integer userId) {
        boolean exists = conversationMemberRepository
                .existsByConversation_IdAndUser_Id(conversationId, userId);

        if (!exists) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет доступа к этому чату");
        }
    }

    private String buildUserFio(Users user) {
        String surname = user.getSurname() != null ? user.getSurname() : "";
        String name = user.getName() != null ? user.getName() : "";
        String midlename = user.getMidlename() != null ? user.getMidlename() : "";

        return (surname + " " + name + " " + midlename).trim();
    }
    @Transactional
    public Integer getOrCreateConversationByRecord(Integer recordId, Integer currentUserId) {
        Registration record = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Users student = record.getStudent();
        Users psychologist = record.getSlot().getPsychologist();

        if (student == null || psychologist == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не удалось определить участников чата");
        }

        Integer studentId = student.getId();
        Integer psychologistId = psychologist.getId();

        if (!currentUserId.equals(studentId) && !currentUserId.equals(psychologistId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет доступа к этой записи");
        }

        return getOrCreateConversation(studentId, psychologistId, currentUserId);
    }
    public Optional<Users> findStudentByConversationId(Integer conversationId, Integer currentUserId) {
        return conversationMemberRepository
                .findByConversationId(conversationId).stream()
                .map(ConversationMember::getUser)
                .filter(u -> !u.getId().equals(currentUserId))
                .findFirst();
    }
    @Transactional
    public void endChat(Integer conversationId, Integer slotId ,  String email) {
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        checkUserInConversation(conversationId, psychologist.getId());

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден"));

        Users student = conversationMemberRepository.findByConversationId(conversationId).stream()
                .map(ConversationMember::getUser)
                .filter(u -> !u.getId().equals(psychologist.getId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден"));

        StatusRegistration status = statusRegistrationRepository.findByName("Завершен")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус не найден"));

        Registration record = registrationRepostory
                .findBySlot_Id(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        record.setStatus(status);
        registrationRepostory.save(record);

        conversation.setIsActive(false);
        conversationRepository.save(conversation);
    }

    @Transactional
    public void saveTherapyReport(Integer conversationId, Integer slotId, String email, TherapyReportCreateDto dto) {
        saveTherapyReportBySlot(slotId, email, dto);
    }
    @Transactional
    public void deleteChat(String email, Integer conversationId) {
        Users student = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        if (student.getRole_id() == null || !"Студент".equals(student.getRole_id().getRoleName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Только студент может отправить заявку на удаление чата");
        }

        Conversation conversation = conversationRepository
                .findVisibleForStudentById(conversationId, student.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не найден или недоступен"));

        String status = conversation.getDeleteRequestStatus() == null
                ? ""
                : conversation.getDeleteRequestStatus().trim();

        if ("На рассмотрении".equalsIgnoreCase(status)) {
            return;
        }

        if ("Одобрен".equalsIgnoreCase(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Удаление этого чата уже подтверждено");
        }

        conversation.setDeleteRequestStatus("На рассмотрении");
        conversation.setDeleteRequestedAt(LocalDateTime.now());
        conversation.setDeleteRequestedBy(student);

        conversation.setDeleteReviewedAt(null);
        conversation.setDeleteReviewedBy(null);

        conversationRepository.save(conversation);
    }
    @Transactional
    public void deleteChatByPsychologist(String email, Integer conversationId) {
        Users psychologist = usersRepository.findByEmail(email).orElseThrow();

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow();

        conversation.setDeleteRequestStatus("Одобрен");
        conversation.setDeleteReviewedAt(LocalDateTime.now());
        conversation.setDeleteReviewedBy(psychologist);

        conversationRepository.save(conversation);
    }
    @Transactional
    public void rejectedChatByPsychologist(String email, Integer conversationId) {
        Users psychologist = usersRepository.findByEmail(email).orElseThrow();

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow();

        conversation.setDeleteRequestStatus("Отклонено");
        conversation.setDeleteReviewedAt(LocalDateTime.now());
        conversation.setDeleteReviewedBy(psychologist);

        conversationRepository.save(conversation);
    }
    @Transactional(readOnly = true)
    public List<Conversation> findPendingDeleteRequestsForPsychologist(String email) {
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Психолог не найден"));

        return conversationRepository.findPendingDeleteRequestsForPsychologist(psychologist.getId());
    }
    @Transactional(readOnly = true)
    public List<StudentChatItemDto> getStudentChats(String email) {
        Users student = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        return conversationRepository.findAllVisibleForStudent(student.getId())
                .stream()
                .map(conversation -> {
                    Users psychologist = conversation.getMembers().stream()
                            .map(ConversationMember::getUser)
                            .filter(u -> u != null && !u.getId().equals(student.getId()))
                            .findFirst()
                            .orElse(null);

                    String deleteStatus = conversation.getDeleteRequestStatus();
                    boolean pendingDeleteRequest = "На рассмотрении".equalsIgnoreCase(
                            deleteStatus == null ? "" : deleteStatus.trim()
                    );

                    return StudentChatItemDto.builder()
                            .conversationId(conversation.getId())
                            .psychologistName(psychologist != null ? buildUserFio(psychologist) : "Психолог не найден")
                            .psychologistEmail(psychologist != null ? psychologist.getEmail() : "")
                            .active(Boolean.TRUE.equals(conversation.getIsActive()))
                            .deleteRequestStatus(deleteStatus)
                            .pendingDeleteRequest(pendingDeleteRequest)
                            .build();
                })
                .toList();
    }
    @Transactional
    public void saveTherapyReportBySlot(Integer slotId, String email, TherapyReportCreateDto dto) {
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Психолог не найден"));

        Registration registration = registrationRepostory.findBySlot_Id(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        if (registration.getSlot() == null || registration.getSlot().getPsychologist() == null
                || !registration.getSlot().getPsychologist().getId().equals(psychologist.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет доступа к этой консультации");
        }

        if (reportRepository.findByRegistration(registration).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отчёт по этой консультации уже сохранён");
        }

        Users student = registration.getStudent();

        Therapy_reports reports = new Therapy_reports();
        reports.setRegistration(registration);
        reports.setStudent(student);
        reports.setPsychologist(psychologist);
        reports.setEmotionalStateBefore(dto.getEmotionalStateBefore());
        reports.setEmotionalStateAfter(dto.getEmotionalStateAfter());
        reports.setSessionNotes(dto.getSessionNotes());
        reports.setRecommendations(dto.getRecommendations());
        reports.setFollowUpNeeded(Boolean.TRUE.equals(dto.getFollowUpNeeded()));
        reports.setCreatedAt(LocalDateTime.now());

        reportRepository.save(reports);
    }
    @Transactional
    public void finishConsultationBySlot(Integer slotId, String email) {
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Психолог не найден"));

        Registration registration = registrationRepostory.findBySlot_Id(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        if (registration.getSlot() == null || registration.getSlot().getPsychologist() == null
                || !registration.getSlot().getPsychologist().getId().equals(psychologist.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет доступа к этой консультации");
        }

        StatusRegistration status = statusRegistrationRepository.findByName("Завершен")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус не найден"));

        registration.setStatus(status);
        registrationRepostory.save(registration);
    }


}

