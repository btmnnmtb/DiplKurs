package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.ComplaintCreateDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ComplaintRepository;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.ComplaintService;
import com.example.Dipl.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class psyRecordPageController {
    private final UsersRepository usersRepository;
    private final RegistrationRepostory  registrationRepostory;
    private final RecordService recordService;
    private final ComplaintService ComplaintService;
    @GetMapping("/psy/recordsPage")
    public String psyRecordsPage(Authentication authentication, Model model) {
        Users user = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        recordService.markCompletedRecordsForPsychologist(authentication.getName());

        var records = registrationRepostory.findBySlot_PsychologistOrderBySlot_StartAtAsc(user);

        String avatarUrl = (user.getAvatarFile() == null) ? null : "/api/files/" + user.getAvatarFile().getId();
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("username", user.getName());
        model.addAttribute("records", records);
        model.addAttribute("roles", user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "Гость");

        return "psyRecordsPage";
    }
    @PostMapping("/psy/records/{id}/cancel")
    public String cancelByPsychologist(@PathVariable Integer id, Authentication auth) {
        recordService.cancelByPsychologist(auth.getName(), id);
        return "redirect:/psy/recordsPage";
    }
    @GetMapping("/psy/records/{id}/available-slots")
    @ResponseBody
    public List<Map<String, Object>> availableSlotsForPsychologist(@PathVariable Integer id,
                                                                   Authentication auth) {
        return recordService.availableSlotsForPsychologist(auth.getName(), id);
    }

    @PostMapping("/psy/records/{id}/reschedule")
    public String rescheduleByPsychologist(@PathVariable Integer id,
                                           @RequestParam Integer newSlotId,
                                           Authentication auth) {
        recordService.rescheduleByPsychologist(auth.getName(), id, newSlotId);
        return "redirect:/psy/recordsPage";
    }
    @GetMapping("/psy/records/{id}/form-data")
    @ResponseBody
    public com.example.Dipl.DTOModel.FormDataViewDto studentFormData(@PathVariable Integer id,
                                                                     Authentication auth) {
        return recordService.getStudentFormDataForRecord(auth.getName(), id);
    }
    @PostMapping("/psy/records/{id}/complaints")
    @ResponseBody
    public ResponseEntity<?> complaint(@PathVariable Integer id,
                                       @Valid @RequestBody ComplaintCreateDto dto,
                                       Authentication auth) {

        ComplaintService.createComplaintForRecord(auth.getName(), id, dto.complaintText());
        return ResponseEntity.ok().build();
    }
}



