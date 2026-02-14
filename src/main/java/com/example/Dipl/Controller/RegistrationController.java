package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.FormDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/registrations")
public class RegistrationController {

    private final UsersRepository usersRepository;
    private final FormDataService formDataService;

    private static final String AFTER_SUCCESS_REDIRECT = "/recordsPage";
}
//
//    @PostMapping("/create")
//    public String createForm(
//            @Valid @ModelAttribute("createFormData") FormDataDto formData,
//            BindingResult bindingResult,
//            Authentication authentication,
//            RedirectAttributes ra,
//            @RequestParam Integer psychologistId
//    ) {
//        if (authentication == null || !authentication.isAuthenticated()
//                || "anonymousUser".equals(authentication.getName())) {
//            return "redirect:/LoginPage";
//        }
//
//        Users me = usersRepository.findByEmail(authentication.getName())
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
//
//        String role = me.getRole_id() != null ? me.getRole_id().getRoleName().trim() : "";
//        if (!"Студент".equals(role)) {
//            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
//        }
//
//        if (bindingResult.hasErrors()) {
//            ra.addFlashAttribute("error",
//                    bindingResult.getFieldErrors().stream()
//                            .map(e -> e.getDefaultMessage())
//                            .findFirst()
//                            .orElse("Ошибка в анкете")
//            );
//
//            ra.addFlashAttribute("openConsultModal", true);
//            ra.addFlashAttribute("createFormData", formData);
//            ra.addFlashAttribute("chosenPsyId", psychologistId);
//            return "redirect:/catalog";
//        }
//
//        formDataService.saveOrUpdateFormData(formData, authentication.getName());
//
//        ra.addFlashAttribute("openBookingModal", true);
//        ra.addFlashAttribute("chosenPsyId", psychologistId);
//        return "redirect:/catalog";
//    }
//}