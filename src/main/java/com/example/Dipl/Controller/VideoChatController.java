package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.TherapyReportCreateDto;
import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.TestAttemptsRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.ChatService;
import com.example.Dipl.service.VideoAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/video")
public class VideoChatController {

    private final VideoAccessService videoAccessService;
    private final UsersRepository usersRepository;
    private final ChatService chatService;
    private final TestAttemptsRepository testAttemptsRepository;

    @GetMapping("/{registrationId}")
    public String videoPage(@PathVariable Integer registrationId,
                            Authentication auth,
                            Model model) {

        Registration reg = videoAccessService.getAllowedRegistration(registrationId, auth.getName());
        Users currentUser = usersRepository.findByEmail(auth.getName()).orElseThrow();

        boolean isPsychologist = currentUser.getRole_id() != null
                && "Психолог".equals(currentUser.getRole_id().getRoleName());
        long studentTestAttemptsCount = 0;

        if (isPsychologist && reg.getStudent() != null) {
            studentTestAttemptsCount = testAttemptsRepository
                    .countAccessibleCompletedAttemptsForStudent(reg.getStudent().getId(), currentUser.getId());
        }

        model.addAttribute("registrationId", reg.getId());
        model.addAttribute("roomId", "video-" + reg.getId());
        model.addAttribute("currentUserId", currentUser.getId());
        model.addAttribute("currentUserName", currentUser.getName());

        model.addAttribute("roles", currentUser.getRole_id() != null ? currentUser.getRole_id().getRoleName() : null);
        model.addAttribute("username", currentUser.getName());

        model.addAttribute("isPsychologist", isPsychologist);
        model.addAttribute("slotId", reg.getSlot() != null ? reg.getSlot().getId() : null);
        model.addAttribute("student", reg.getStudent());
        model.addAttribute("psychologist", reg.getSlot() != null ? reg.getSlot().getPsychologist() : null);
        model.addAttribute("studentTestAttemptsCount", studentTestAttemptsCount);

        if (isPsychologist) {
            model.addAttribute("exitUrl", "/psy/recordsPage");
        } else {
            model.addAttribute("exitUrl", "/recordsPage");
        }

        return "video-chat";
    }

    @PostMapping("/consultations/{slotId}/report")
    @ResponseBody
    public ResponseEntity<?> saveVideoTherapyReport(@PathVariable Integer slotId,
                                                    @RequestBody TherapyReportCreateDto dto,
                                                    Authentication auth) {
        chatService.saveTherapyReportBySlot(slotId, auth.getName(), dto);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping("/consultations/{slotId}/finish")
    @ResponseBody
    public ResponseEntity<?> finishVideoConsultation(@PathVariable Integer slotId,
                                                     Authentication auth) {
        chatService.finishConsultationBySlot(slotId, auth.getName());
        return ResponseEntity.ok(Map.of("ok", true));
    }
}