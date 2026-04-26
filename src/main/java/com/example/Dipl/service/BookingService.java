package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final ScheduleSlotsRepository slotsRepo;
    private final RegistrationRepostory regRepo;
    private final PsyProfileLocationRepository pplRepo;
    private final StatusRegistrationRepository statusRepo;
    private final UsersRepository usersRepo;
    private final LocationsRepository locationsRepo;

    @Audit(action = AuditAction.CREATE)
    @Transactional
    public void book(Integer slotId, Integer studentId, Integer locationId) {


        ScheduleSlots slot = slotsRepo.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Слот не найден"));

        ZoneId MOSCOW = ZoneId.of("Europe/Moscow");

        ZonedDateTime start = slot.getStartAt().atZoneSameInstant(MOSCOW);
        ZonedDateTime end   = slot.getEndAt().atZoneSameInstant(MOSCOW);


        if (!"Свободен".equalsIgnoreCase(slot.getStatus().getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Это время уже занято");
        }
        DayOfWeek dow = start.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя записаться на выходные");
        }
        LocalTime tStart = start.toLocalTime();
        LocalTime tEnd   = end.toLocalTime();

        if (tStart.isBefore(LocalTime.of(8, 0)) || tEnd.isAfter(LocalTime.of(20, 0))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Запись доступна с 08:00 до 20:00");
        }

        Integer psyId = slot.getPsychologist().getId();

        boolean allowed = pplRepo.existsByIdPsyUserIdAndIdLocationId(psyId, locationId);
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Психолог не принимает в выбранном месте");
        }

        Users student = usersRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден"));

        Locations location = locationsRepo.findById(locationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Локация не найдена"));

        StatusRegistration created = statusRepo.findByName("В процессе")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Нет статуса 'В процессе' в status_registration"
                ));


        Registration reg = new Registration();
        reg.setSlot(slot);
        reg.setStudent(student);
        reg.setLocation(location);
        reg.setStatus(created);
        regRepo.save(reg);

        StatusRegistration booked = statusRepo.findByName("Занято")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Нет статуса 'Занято' в status_registration"
                ));
        slot.setStatus(booked);
        slot.setBookedBy(student);
        slotsRepo.save(slot);
    }
}