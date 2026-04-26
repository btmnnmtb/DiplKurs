package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.model.ScheduleSlots;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.*;
import com.example.Dipl.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class MainPageController {
    private final UsersRepository usersRepository;
    private final FormDataService formDataService;
    private final LocationsRepository locationsRepository;
   private final BookingService  bookingService;
   private final SlotGenerationService slotGenerationService;
   private final EmailService emailService;


    @GetMapping("/testEmail")
    @ResponseBody
    public String testEmail(Authentication authentication) {
        String email = authentication.getName();
        emailService.sendReminder(email, "Тест", "Письмо из приложения");
        return "ok";
    }
    @GetMapping("/generate-slots")
    @ResponseBody
    public String gen() {
        slotGenerationService.ensureSlotsForNextWorkingDays(3, 60);
        return "ok";
    }

    @GetMapping("/MainPage")
    public String mainPage(Model model, Authentication authentication) {

        String role = "Гость";
        String displayName = null;
        String avatarUrl = null;

        FormDataDto savedForm = new FormDataDto("", "", null, null);

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            savedForm = formDataService.getOrEmpty(email);

            if (user != null) {
                displayName = user.getName();
                if (user.getRole_id() != null) {
                    role = user.getRole_id().getRoleName().trim();
                }
                if (user.getAvatarFile() != null) {
                    avatarUrl = "/api/files/" + user.getAvatarFile().getId();
                }
            }
        }

        boolean isStudent = "Студент".equals(role);

        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("isStudent", isStudent);

        model.addAttribute("locations", locationsRepository.findAll());
        model.addAttribute("psychologists", usersRepository.findAllPsychologists());

        model.addAttribute("form", savedForm);

        if (!model.containsAttribute("createFormData")) {
            model.addAttribute("createFormData", savedForm);
        }

        return "MainPage";
    }









}
