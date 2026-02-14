package com.example.Dipl.service;

import com.example.Dipl.model.ScheduleSlots;
import com.example.Dipl.model.StatusRegistration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ScheduleSlotsRepository;
import com.example.Dipl.repository.StatusRegistrationRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotGenerationService {

    private final UsersRepository usersRepository;
    private final ScheduleSlotsRepository slotsRepo;
    private final StatusRegistrationRepository statusRepo;

    private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");

    @Transactional
    public void ensureSlotsForNextWorkingDays(int daysAhead, int stepMinutes) {
        StatusRegistration free = statusRepo.findByName("Свободен")
                .orElseThrow(() -> new IllegalStateException("Нет статуса 'Свободен'"));

        List<Users> psychologists = usersRepository.findAllPsychologists();

        LocalDate today = LocalDate.now(MOSCOW);

        for (Users psy : psychologists) {
            // набираем ближайшие N рабочих дней
            List<LocalDate> targetDays = new ArrayList<>();
            LocalDate d = today.plusDays(1); // начинаем с завтра
            while (targetDays.size() < daysAhead) {
                DayOfWeek dow = d.getDayOfWeek();
                if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                    targetDays.add(d);
                }
                d = d.plusDays(1);
            }

            for (LocalDate day : targetDays) {
                generateDayIfMissing(psy, day, free, stepMinutes);
            }
        }
    }

    private void generateDayIfMissing(Users psy, LocalDate day, StatusRegistration free, int stepMinutes) {
        // слоты с 08:00 до 20:00 (например по 60 минут, или stepMinutes)
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(20, 0);

        ZonedDateTime zStart = ZonedDateTime.of(day, start, MOSCOW);
        ZonedDateTime zEnd = ZonedDateTime.of(day, end, MOSCOW);

        for (ZonedDateTime t = zStart; t.isBefore(zEnd); t = t.plusMinutes(stepMinutes)) {
            ZonedDateTime t2 = t.plusMinutes(stepMinutes);
            if (t2.isAfter(zEnd)) break;

            OffsetDateTime startAt = t.toOffsetDateTime();
            OffsetDateTime endAt = t2.toOffsetDateTime();

            // защита от дублей
            if (slotsRepo.existsByPsychologistIdAndStartAt(psy.getId(), startAt)) {
                continue;
            }

            ScheduleSlots slot = new ScheduleSlots();
            slot.setPsychologist(psy);
            slot.setStartAt(startAt);
            slot.setEndAt(endAt);
            slot.setStatus(free);
            slot.setBookedBy(null); // важно: должен быть nullable
            // createdAt лучше отдавать БД default now() или @CreationTimestamp

            slotsRepo.save(slot);
        }
    }
}
