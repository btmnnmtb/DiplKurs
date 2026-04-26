package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.FormDataViewDto;
import com.example.Dipl.DTOModel.TherapyReportCreateDto;
import com.example.Dipl.DTOModel.TherapyReportViewDto;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional
@RequiredArgsConstructor
public class RecordService {
    private final RegistrationRepostory registrationRepostory;
    private final UsersRepository usersRepository;
    private final FormDataRepository formDataRepository;
    private final ScheduleSlotsRepository scheduleSlotsRepository;
    private final StatusRegistrationRepository statusRegistrationRepository;
    private final ReportRepository reportRepository;
    private final EmailService emailService;
    @Audit(action = AuditAction.CREATE)
    public void create(String email, Integer slotId) {

        Users user = usersRepository.findByEmail(email)
                .orElseThrow();

        FormData form = formDataRepository
                .findTopByUsersOrderByIdDesc(user)
                .orElseThrow(() -> new IllegalStateException("Анкета не заполнена"));

        ScheduleSlots slot = scheduleSlotsRepository.findById(slotId)
                .orElseThrow();

        if (slot.getStatus() == null || !"Свободен".equalsIgnoreCase(slot.getStatus().getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Это время уже занято");
        }

        StatusRegistration busy = statusRegistrationRepository.findByName("Занято")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус 'Занято' не найден"));

        StatusRegistration assigned = statusRegistrationRepository.findByName("Назначен")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус 'Назначен' не найден"));

        slot.setStatus(busy);
        slot.setBookedBy(user);
        scheduleSlotsRepository.save(slot);

        Registration reg = new Registration();
        reg.setSlot(slot);
        reg.setStudent(user);
        reg.setStatus(assigned);

        registrationRepostory.save(reg);
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void cancel(String email, Integer registrationId) {
        Users user = usersRepository.findByEmail(email).orElseThrow();

        Registration reg = registrationRepostory.findByIdAndStudent(registrationId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        ScheduleSlots slot = reg.getSlot();
        Users student = reg.getStudent();
        Users psychologist = slot.getPsychologist();

        boolean actual = slot.getStartAt().isAfter(OffsetDateTime.now());
        if (actual) {
            StatusRegistration free = statusRegistrationRepository.findByName("Свободен")
                    .orElseThrow();
            slot.setStatus(free);
            scheduleSlotsRepository.save(slot);
        }

        StatusRegistration canceled = statusRegistrationRepository.findByName("Отменен")
                .orElseThrow();
        reg.setStatus(canceled);
        registrationRepostory.save(reg);

        String whoCancelled = ((user.getSurname() != null ? user.getSurname() : "") + " "
                + (user.getName() != null ? user.getName() : "") + " "
                + (user.getMidlename() != null ? user.getMidlename() : "")).trim();

        String psychologistName = ((psychologist.getSurname() != null ? psychologist.getSurname() : "") + " "
                + (psychologist.getName() != null ? psychologist.getName() : "") + " "
                + (psychologist.getMidlename() != null ? psychologist.getMidlename() : "")).trim();

        String dateTime = emailService.formatDateTime(slot.getStartAt());

        try {
            emailService.sendAppointmentCancelled(
                    student.getEmail(),
                    whoCancelled,
                    psychologistName,
                    dateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            emailService.sendAppointmentCancelled(
                    psychologist.getEmail(),
                    whoCancelled,
                    psychologistName,
                    dateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        slot.setBookedBy(null);
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void reschedule(String email, Integer registrationId, Integer newSlotId) {
        Users user = usersRepository.findByEmail(email).orElseThrow();

        Registration reg = registrationRepostory.findByIdAndStudent(registrationId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        ScheduleSlots newSlot = scheduleSlotsRepository.findByIdForUpdate(newSlotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Слот не найден"));

        if (!newSlot.getStartAt().isAfter(OffsetDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя перенести на прошедшее время");
        }

        if (!"Свободен".equalsIgnoreCase(newSlot.getStatus().getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Это время уже занято");
        }

        if (!Objects.equals(reg.getSlot().getPsychologist().getId(), newSlot.getPsychologist().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Можно переносить только к тому же психологу");
        }

        ScheduleSlots oldSlot = reg.getSlot();
        Users student = reg.getStudent();
        Users psychologist = oldSlot.getPsychologist();

        String oldDateTime = oldSlot.getStartAt()
                .atZoneSameInstant(java.time.ZoneId.of("Europe/Moscow"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

        String newDateTime = newSlot.getStartAt()
                .atZoneSameInstant(java.time.ZoneId.of("Europe/Moscow"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

        if (oldSlot.getStartAt().isAfter(OffsetDateTime.now())) {
            StatusRegistration free = statusRegistrationRepository.findByName("Свободен").orElseThrow();
            oldSlot.setStatus(free);
            scheduleSlotsRepository.save(oldSlot);
        }

        StatusRegistration booked = statusRegistrationRepository.findByName("Занято").orElseThrow();
        newSlot.setStatus(booked);
        scheduleSlotsRepository.save(newSlot);

        reg.setSlot(newSlot);
        registrationRepostory.save(reg);

        String psychologistName = ((psychologist.getSurname() != null ? psychologist.getSurname() : "") + " "
                + (psychologist.getName() != null ? psychologist.getName() : "") + " "
                + (psychologist.getMidlename() != null ? psychologist.getMidlename() : "")).trim();

        try {
            emailService.sendAppointmentRescheduled(
                    student.getEmail(),
                    psychologistName,
                    oldDateTime,
                    newDateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            emailService.sendAppointmentRescheduled(
                    psychologist.getEmail(),
                    psychologistName,
                    oldDateTime,
                    newDateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void cancelByPsychologist(String email, Integer recordId) {

        Users psy = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Registration reg = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        if (reg.getSlot().getPsychologist() == null ||
                !reg.getSlot().getPsychologist().getId().equals(psy.getId())) {
            throw new RuntimeException("Forbidden");
        }

        ScheduleSlots slot = reg.getSlot();
        Users student = reg.getStudent();

        String dateTime = slot.getStartAt()
                .atZoneSameInstant(java.time.ZoneId.of("Europe/Moscow"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

        if (slot.getStartAt().isAfter(OffsetDateTime.now())) {
            StatusRegistration free = statusRegistrationRepository
                    .findByName("Свободен")
                    .orElseThrow();

            slot.setStatus(free);
            scheduleSlotsRepository.save(slot);
        }

        StatusRegistration canceled = statusRegistrationRepository
                .findByName("Отменен")
                .orElseThrow();

        reg.setStatus(canceled);
        registrationRepostory.save(reg);

        String whoCancelled = ((psy.getSurname() != null ? psy.getSurname() : "") + " "
                + (psy.getName() != null ? psy.getName() : "") + " "
                + (psy.getMidlename() != null ? psy.getMidlename() : "")).trim();

        String psychologistName = whoCancelled;

        try {
            emailService.sendAppointmentCancelled(
                    student.getEmail(),
                    whoCancelled,
                    psychologistName,
                    dateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            emailService.sendAppointmentCancelled(
                    psy.getEmail(),
                    whoCancelled,
                    psychologistName,
                    dateTime
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> availableSlotsForPsychologist(String email, Integer recordId) {

        Users psy = usersRepository.findByEmail(email).orElseThrow();

        Registration record = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        // доступ только своему психологу
        if (record.getSlot().getPsychologist() == null ||
                !record.getSlot().getPsychologist().getId().equals(psy.getId())) {
            throw new RuntimeException("Forbidden");
        }

        var after = record.getSlot().getStartAt();

        StatusRegistration free = statusRegistrationRepository.findByName("Свободен")
                .orElseThrow();

        var slots = scheduleSlotsRepository.findFreeByPsychologist(psy.getId(), after, free);
        System.out.println("AVAILABLE_SLOTS_FOR_PSY CALLED. recordId=" + recordId);
        System.out.println("after=" + after);
        System.out.println("psyId=" + psy.getId());

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm");
        return slots.stream().map(s -> Map.<String, Object>of(
                "id", s.getId(),
                "label", s.getStartAt()
                        .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                        .format(fmt)
        )).toList();
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void rescheduleByPsychologist(String email, Integer recordId, Integer newSlotId) {

        Users psy = usersRepository.findByEmail(email).orElseThrow();

        Registration reg = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        // Проверка владельца
        if (reg.getSlot().getPsychologist() == null ||
                !reg.getSlot().getPsychologist().getId().equals(psy.getId())) {
            throw new RuntimeException("Forbidden");
        }

        ScheduleSlots oldSlot = reg.getSlot();
        var oldStart = reg.getSlot().getStartAt();

        ScheduleSlots newSlot = scheduleSlotsRepository.findById(newSlotId)
                .orElseThrow(() -> new RuntimeException("Новый слот не найден"));

        // Новый слот должен принадлежать этому психологу
        if (newSlot.getPsychologist() == null ||
                !newSlot.getPsychologist().getId().equals(psy.getId())) {
            throw new RuntimeException("Нельзя перенести на слот другого психолога");
        }
        var newStart = newSlot.getStartAt();


        StatusRegistration free = statusRegistrationRepository.findByName("Свободен")
                .orElseThrow(() -> new RuntimeException("Статус 'Свободен' не найден в БД"));

        StatusRegistration busy = statusRegistrationRepository.findByName("Занято")
                .orElseThrow(() -> new RuntimeException("Статус 'Занято' не найден в БД"));

        // Новый слот должен быть свободен
        if (newSlot.getStatus() == null || !newSlot.getStatus().getId().equals(free.getId())) {
            throw new RuntimeException("Слот уже занят");
        }

        if (oldSlot.getStartAt().isAfter(OffsetDateTime.now())) {
            oldSlot.setStatus(free);
            scheduleSlotsRepository.save(oldSlot);
        }

        // 2) назначить новый слот
        reg.setSlot(newSlot);

        // 3) пометить новый слот как занятый
        newSlot.setStatus(busy);
        scheduleSlotsRepository.save(newSlot);

        // 4) сохранить запись
        registrationRepostory.save(reg);


    }
    @Transactional(readOnly = true)
    public FormDataViewDto getStudentFormDataForRecord(String psyEmail, Integer recId) {

        var psy = usersRepository.findByEmail(psyEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        Registration rec = registrationRepostory.findById(recId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        if (rec.getSlot() == null || rec.getSlot().getPsychologist() == null
                || !rec.getSlot().getPsychologist().getId().equals(psy.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к анкете");
        }

        var student = rec.getStudent();
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден");
        }

        var form = formDataRepository.findTopByUsersOrderByIdDesc(student)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Анкета не заполнена"));

        return new FormDataViewDto(
                form.getProblems(),
                form.getProblemDuration(),
                form.getImpactStudy(),
                form.getImpactSleep()
        );

    }
    @Transactional
    public void markCompletedRecordsForPsychologist(String email) {
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Психолог не найден"));

        StatusRegistration completed = statusRegistrationRepository.findByName("Завершен")
                .orElseThrow(() -> new RuntimeException("Статус 'Завершен' не найден"));

        var records = registrationRepostory.findBySlot_PsychologistOrderBySlot_StartAtAsc(psychologist);
        OffsetDateTime now = OffsetDateTime.now();

        for (Registration reg : records) {
            if (reg.getSlot() == null || reg.getSlot().getStartAt() == null) {
                continue;
            }

            String currentStatus = reg.getStatus() != null ? reg.getStatus().getName() : null;

            if (currentStatus != null && currentStatus.equalsIgnoreCase("Отменен")) {
                continue;
            }

            boolean appointmentFinished = reg.getSlot().getStartAt().plusMinutes(60).isBefore(now);

            if (appointmentFinished) {
                reg.setStatus(completed);
                registrationRepostory.save(reg);
            }
        }
    }

    public TherapyReportViewDto getTherapyReportForStudent(Integer recordId, String email) {
        Registration registration = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        Users student = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        if (!registration.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException("Нет доступа к этому отчёту");
        }

        Therapy_reports report =reportRepository.findByRegistration(registration)
                .orElseThrow(() -> new RuntimeException("Отчёт не найден"));

        TherapyReportViewDto dto = new TherapyReportViewDto();
        dto.setEmotionalStateBefore(report.getEmotionalStateBefore());
        dto.setEmotionalStateAfter(report.getEmotionalStateAfter());
        dto.setSessionNotes(report.getSessionNotes());
        dto.setRecommendations(report.getRecommendations());
        dto.setFollowUpNeeded(report.getFollowUpNeeded());
        dto.setCreatedAt(report.getCreatedAt());

        return dto;
    }
}








