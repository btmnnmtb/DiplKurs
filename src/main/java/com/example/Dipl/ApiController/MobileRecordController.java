package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.MobileAvailableSlotDto;
import com.example.Dipl.DTOModel.MobileRecordDto;
import com.example.Dipl.DTOModel.MobileRescheduleRequestDto;
import com.example.Dipl.model.StatusRegistration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.ScheduleSlotsRepository;
import com.example.Dipl.repository.StatusRegistrationRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/records")
public class MobileRecordController {

    private final UsersRepository usersRepository;
    private final RegistrationRepostory registrationRepostory;
    private final ScheduleSlotsRepository scheduleSlotsRepository;
    private final StatusRegistrationRepository statusRegistrationRepository;
    private final RecordService recordService;

    @GetMapping
    public List<MobileRecordDto> getMyRecords(Authentication authentication) {
        Users user = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        var records = registrationRepostory.findByStudentOrderBySlot_StartAtAsc(user);

        OffsetDateTime now = OffsetDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm", new Locale("ru"));

        return records.stream().map(rec -> {
            String statusName = rec.getStatus() != null ? rec.getStatus().getName() : "—";
            boolean isClosed = "Завершен".equals(statusName) || "Отменен".equals(statusName);
            boolean isFinished = "Завершен".equals(statusName);

            boolean isInTimeWindow =
                    !now.isBefore(rec.getSlot().getStartAt())
                            && now.isBefore(rec.getSlot().getEndAt());

            boolean canStartChat =
                    !isClosed && isInTimeWindow;

            boolean canStartVideo =
                    !isClosed
                            && rec.getLocation() != null
                            && "Видеочат".equalsIgnoreCase(rec.getLocation().getName());

            String psychologistName = rec.getSlot().getPsychologist() != null
                    ? ((rec.getSlot().getPsychologist().getSurname() != null ? rec.getSlot().getPsychologist().getSurname() : "") + " "
                    + (rec.getSlot().getPsychologist().getName() != null ? rec.getSlot().getPsychologist().getName() : "") + " "
                    + (rec.getSlot().getPsychologist().getMidlename() != null ? rec.getSlot().getPsychologist().getMidlename() : "")).trim()
                    : "—";

            String avatarUrl = (rec.getSlot().getPsychologist() != null && rec.getSlot().getPsychologist().getAvatarFile() != null)
                    ? "/api/files/" + rec.getSlot().getPsychologist().getAvatarFile().getId()
                    : "/images/default-avatar.png";

            String startLabel = rec.getSlot().getStartAt()
                    .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                    .format(fmt);

            return new MobileRecordDto(
                    rec.getId(),
                    psychologistName,
                    avatarUrl,
                    statusName,
                    startLabel,
                    rec.getLocation() != null ? rec.getLocation().getName() : "—",
                    60,
                    isClosed,
                    isFinished,
                    !isClosed,
                    !isClosed,
                    canStartChat,
                    canStartVideo
            );
        }).toList();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Integer id, Authentication auth) {
        recordService.cancel(auth.getName(), id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/available-slots")
    public List<MobileAvailableSlotDto> availableSlots(@PathVariable Integer id, Authentication auth) {
        var record = registrationRepostory.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!record.getStudent().getEmail().equals(auth.getName())) {
            throw new RuntimeException("Forbidden");
        }

        var psy = record.getSlot().getPsychologist();
        var after = OffsetDateTime.now();

        StatusRegistration free = statusRegistrationRepository.findByName("Свободен")
                .orElseThrow();

        Integer currentSlotId = record.getSlot().getId();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm", new Locale("ru"));

        return scheduleSlotsRepository.findFreeByPsychologist(psy.getId(), after, free)
                .stream()
                .filter(s -> !s.getId().equals(currentSlotId))
                .map(s -> new MobileAvailableSlotDto(
                        s.getId(),
                        s.getStartAt()
                                .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                                .format(fmt)
                ))
                .toList();
    }

    @PostMapping("/{id}/reschedule")
    public ResponseEntity<Void> reschedule(@PathVariable Integer id,
                                           @RequestBody MobileRescheduleRequestDto request,
                                           Authentication auth) {
        recordService.reschedule(auth.getName(), id, request.getNewSlotId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{recordId}/therapy-report")
    public ResponseEntity<?> getTherapyReport(@PathVariable Integer recordId, Authentication auth) {
        return ResponseEntity.ok(recordService.getTherapyReportForStudent(recordId, auth.getName()));
    }
}