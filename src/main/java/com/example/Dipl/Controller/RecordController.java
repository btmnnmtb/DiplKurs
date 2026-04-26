package com.example.Dipl.Controller;

import com.example.Dipl.model.StatusRegistration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.ScheduleSlotsRepository;
import com.example.Dipl.repository.StatusRegistrationRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class RecordController {
    private final UsersRepository  usersRepository;
    private final ScheduleSlotsRepository scheduleSlotsRepository;
    private final RegistrationRepostory  registrationRepostory;
    private final RecordService recordService;
    private final StatusRegistrationRepository statusRegistrationRepository;

    @GetMapping("/recordsPage")
    public String recordsPage(Authentication authentication, Model model) {
        Users user = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        var records = registrationRepostory.findByStudentOrderBySlot_StartAtAsc(user);

        String avatarUrl = (user.getAvatarFile() == null) ? null : "/api/files/" + user.getAvatarFile().getId();
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("username", user.getName());
        model.addAttribute("records", records);
        model.addAttribute("roles", user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "Гость");


        return "recordsPage";
    }
    @PostMapping("/records/{id}/cancel")
    public String cancel(@PathVariable Integer id, Authentication auth) {
        recordService.cancel(auth.getName(), id);
        return "redirect:/recordsPage";
    }
    @GetMapping("/records/{id}/available-slots")
    @ResponseBody
    public List<Map<String, Object>> availableSlots(@PathVariable Integer id,
                                                    Authentication auth) {

        var record = registrationRepostory.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!record.getStudent().getEmail().equals(auth.getName())) {
            throw new RuntimeException("Forbidden");
        }

        // 2) Психолог из текущего слота
        var psy = record.getSlot().getPsychologist();
        var after = OffsetDateTime.now();
        StatusRegistration free = statusRegistrationRepository.findByName("Свободен")
                .orElseThrow();
        Integer currentSlotId = record.getSlot().getId();

        var slots = scheduleSlotsRepository.findFreeByPsychologist(psy.getId(), after, free)
                .stream()
                .filter(s -> !s.getId().equals(currentSlotId))
                .toList();


        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm");

        return slots.stream().map(s -> Map.<String, Object>of(
                "id", s.getId(),
                "label", s.getStartAt()
                        .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                        .format(fmt)
        )).toList();
    }

    @PostMapping("/records/{id}/reschedule")
    public String reschedule(@PathVariable Integer id,
                             @RequestParam Integer newSlotId,
                             Authentication auth) {
        recordService.reschedule(auth.getName(), id, newSlotId);
        return "redirect:/recordsPage";
    }
    @GetMapping("/records/{recordId}/therapy-report")
    @ResponseBody
    public ResponseEntity<?> getTherapyReport(@PathVariable Integer recordId, Authentication auth) {
        return ResponseEntity.ok(recordService.getTherapyReportForStudent(recordId, auth.getName()));
    }


}
