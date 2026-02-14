package com.example.Dipl.service;

import com.example.Dipl.DTOModel.FormDataViewDto;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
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

    public void create(String email, Integer slotId) {

        Users user = usersRepository.findByEmail(email)
                .orElseThrow();

        FormData form = formDataRepository
                .findTopByUsersOrderByIdDesc(user)
                .orElseThrow(() -> new IllegalStateException("Анкета не заполнена"));

        ScheduleSlots slot = scheduleSlotsRepository.findById(slotId)
                .orElseThrow();


        StatusRegistration accepted = statusRegistrationRepository.findByName("Принят")
                .orElseThrow();

        slot.setStatus(accepted);

        Registration reg = new Registration();
        reg.setSlot(slot);
        reg.setStudent(user);
        registrationRepostory.save(reg);
    }
    @Transactional
    public void cancel(String email, Integer registrationId) {
        Users user = usersRepository.findByEmail(email).orElseThrow();

        Registration reg = registrationRepostory.findByIdAndStudent(registrationId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        ScheduleSlots slot = reg.getSlot();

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


    }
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
    }
    @Transactional
    public void cancelByPsychologist(String email, Integer recordId) {

        Users psy = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Registration reg = registrationRepostory.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        // Проверка: запись должна принадлежать этому психологу
        if (reg.getSlot().getPsychologist() == null ||
                !reg.getSlot().getPsychologist().getId().equals(psy.getId())) {
            throw new RuntimeException("Forbidden");
        }

        ScheduleSlots slot = reg.getSlot();

        // Если приём ещё не начался — освобождаем слот
        if (slot.getStartAt().isAfter(OffsetDateTime.now())) {
            StatusRegistration free = statusRegistrationRepository
                    .findByName("Свободен")
                    .orElseThrow();

            slot.setStatus(free);
            scheduleSlotsRepository.save(slot);
        }

        // Меняем статус записи
        StatusRegistration canceled = statusRegistrationRepository
                .findByName("Отменен")
                .orElseThrow();

        reg.setStatus(canceled);
        registrationRepostory.save(reg);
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

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm");
        return slots.stream().map(s -> Map.<String, Object>of(
                "id", s.getId(),
                "label", s.getStartAt()
                        .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                        .format(fmt)
        )).toList();
    }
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
}








