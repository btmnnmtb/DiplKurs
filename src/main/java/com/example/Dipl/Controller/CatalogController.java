package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.CreateReviewDto;
import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.DTOModel.PsychologistCardDto;
import com.example.Dipl.model.Conversation;
import com.example.Dipl.model.PsyReview;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ConversationRepository;
import com.example.Dipl.repository.PsyProfileRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.BookingService;
import com.example.Dipl.service.ChatService;
import com.example.Dipl.service.CommentsService;
import com.example.Dipl.service.FormDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
public class CatalogController {

    private final UsersRepository usersRepository;
    private final PsyProfileRepository psyProfileRepository;
    private final ConversationRepository conversationRepository;
    private final FormDataService formDataService;
    private final BookingService bookingService;
    private final CommentsService commentsService;
    private final ChatService chatService;

    @GetMapping("/catalog")
    public String catalog(Model model, Authentication authentication) {

        String role = "Гость";
        String displayName = null;
        String avatarUrl = null;

        // по умолчанию пустая анкета
        FormDataDto savedForm = new FormDataDto("", "", null, null);

        boolean hasFormData = false;

        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            savedForm = formDataService.getOrEmpty(email);
            hasFormData = formDataService.hasFormData(email);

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
        model.addAttribute("hasFormData", hasFormData);

        if (!model.containsAttribute("createFormData")) {
            model.addAttribute("createFormData", savedForm);
        }

        List<PsychologistCardDto> baseCards = psyProfileRepository.findCatalogCards();
        List<PsychologistCardDto> cards = baseCards;

        if (isStudent && authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            Users student = usersRepository.findByEmail(authentication.getName()).orElse(null);

            if (student != null) {
                cards = baseCards.stream()
                        .map(p -> {
                            Conversation conversation = conversationRepository
                                    .findConversationBetweenStudentAndPsychologist(student.getId(), p.id())
                                    .orElse(null);

                            return new PsychologistCardDto(
                                    p.id(),
                                    p.fullName(),
                                    p.age(),
                                    p.avatarUrl(),
                                    p.workExperience(),
                                    p.educationName(),
                                    conversation != null ? conversation.getId() : null,
                                    conversation != null ? conversation.getDeleteRequestStatus() : null
                            );
                        })
                        .toList();
            }
        }

        model.addAttribute("psychologists", cards);

        return "Catalog";
    }
    @PostMapping("/registrations/book")
    public String book(
            @RequestParam Integer slotId,
            @RequestParam Integer psychologistId,
            @RequestParam Integer locationId,
            Authentication authentication,
            RedirectAttributes ra
    ) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        try {
            bookingService.book(slotId, me.getId(), locationId);
            ra.addFlashAttribute("msg", "Вы успешно записались!");
            return "redirect:/MainPage";
        } catch (ResponseStatusException ex) {
            ra.addFlashAttribute("error", ex.getReason());
            ra.addFlashAttribute("openBookingModal", true);
            return "redirect:/catalog";
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Ошибка сохранения (ограничение БД). Возможно слот уже заняли.");
            ra.addFlashAttribute("openBookingModal", true);
            return "redirect:/catalog";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getClass().getSimpleName() + ": " + ex.getMessage());
            ra.addFlashAttribute("openBookingModal", true);
            return "redirect:/catalog";
        }

    }
    @PostMapping("/registrations/create")
    public String saveForm(
            @ModelAttribute("createFormData") @Valid FormDataDto dto,
            BindingResult br,
            @RequestParam Integer psychologistId,
            @RequestParam(required = false) String psychologistName,
            Authentication authentication,
            RedirectAttributes ra
    ) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.createFormData", br);
            ra.addFlashAttribute("createFormData", dto);
            ra.addFlashAttribute("openConsultModal", true);
            ra.addFlashAttribute("chosenPsyId", psychologistId);
            ra.addFlashAttribute("chosenPsyName", psychologistName);
            return "redirect:/catalog";
        }

        formDataService.saveOrUpdateFormData(dto, me.getEmail());

        ra.addFlashAttribute("openBookingModal", true);
        ra.addFlashAttribute("chosenPsyId", psychologistId);
        ra.addFlashAttribute("chosenPsyName", psychologistName);

        return "redirect:/catalog";
    }
    @PostMapping("/{conversationId}/delete")
    public String deleteChatRequest(@PathVariable Integer conversationId,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        try {
            chatService.deleteChat(auth.getName(), conversationId);
            ra.addFlashAttribute("toastSuccess", "Заявка на удаление чата отправлена психологу");
        } catch (Exception e) {
            ra.addFlashAttribute("toastError", e.getMessage());
        }

        return "redirect:/catalog";
    }


}