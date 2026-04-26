package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.StudentRegistrationConfirmDto;
import com.example.Dipl.model.UsersStatus;
import com.example.Dipl.repository.RolesRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import com.example.Dipl.service.EmailService;
import com.example.Dipl.service.RegistrationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.Dipl.DTOModel.StudentRegisterRequest;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class RegistrationPage {
    public final RolesRepository rolesRepository;
    public final UsersRepository usersRepository;
    public final UsersStatusRepository usersStatusRepository;
    public final RegistrationService registrationService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final String SESSION_PENDING_STUDENT_FORM = "pendingStudentRegistrationForm";
    private static final String SESSION_STUDENT_REG_CODE = "studentRegistrationCode";
    private static final String SESSION_STUDENT_REG_CODE_EXPIRES = "studentRegistrationCodeExpiresAt";

    @GetMapping("/RegistrationPage")
    public String registrationPage(Model model) {
        model.addAttribute("form", new StudentRegisterRequest());
        return "RegistrationPage";
    }
    @PostMapping("/RegistrationPage")
    public String registration(
            @Valid @ModelAttribute("form") StudentRegisterRequest form,
            BindingResult br,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (form.getEmail() != null) {
            form.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));
        }

        if (!Objects.equals(form.getPassword(), form.getPasswordRepeat())) {
            br.rejectValue("passwordRepeat", "error.passwordRepeat", "Пароли не совпадают");
        }

        if (form.getEmail() != null && !form.getEmail().isBlank()
                && usersRepository.existsByEmailIgnoreCase(form.getEmail())) {
            br.rejectValue("email", "error.email", "Пользователь с такой почтой уже существует");
        }

        if (br.hasErrors()) {
            return "RegistrationPage";
        }

        String code = generateCode();

        session.setAttribute(SESSION_PENDING_STUDENT_FORM, form);
        session.setAttribute(SESSION_STUDENT_REG_CODE, code);
        session.setAttribute(SESSION_STUDENT_REG_CODE_EXPIRES, OffsetDateTime.now().plusMinutes(10));

        emailService.sendStudentRegistrationCode(form.getEmail(), code);

        redirectAttributes.addFlashAttribute("success", "Код подтверждения отправлен на указанную почту.");
        return "redirect:/RegistrationConfirm";
    }
    @GetMapping("/RegistrationConfirm")
    public String registrationConfirmPage(Model model, HttpSession session) {
        StudentRegisterRequest pendingForm =
                (StudentRegisterRequest) session.getAttribute(SESSION_PENDING_STUDENT_FORM);

        if (pendingForm == null) {
            model.addAttribute("error", "Сначала заполните форму регистрации.");
            model.addAttribute("form", new StudentRegisterRequest());
            return "RegistrationPage";
        }

        StudentRegistrationConfirmDto dto = new StudentRegistrationConfirmDto();
        dto.setEmail(pendingForm.getEmail());

        model.addAttribute("confirmDto", dto);
        return "RegistrationConfirm";
    }
    @PostMapping("/RegistrationConfirm")
    public String confirmStudentRegistration(
            @Valid @ModelAttribute("confirmDto") StudentRegistrationConfirmDto dto,
            BindingResult br,
            Model model,
            HttpSession session
    ) {
        StudentRegisterRequest pendingForm =
                (StudentRegisterRequest) session.getAttribute(SESSION_PENDING_STUDENT_FORM);

        String expectedCode = (String) session.getAttribute(SESSION_STUDENT_REG_CODE);
        OffsetDateTime expiresAt =
                (OffsetDateTime) session.getAttribute(SESSION_STUDENT_REG_CODE_EXPIRES);

        if (pendingForm == null || expectedCode == null || expiresAt == null) {
            model.addAttribute("error", "Сессия подтверждения истекла. Заполните регистрацию заново.");
            model.addAttribute("form", new StudentRegisterRequest());
            clearStudentRegistrationSession(session);
            return "RegistrationPage";
        }

        dto.setEmail(pendingForm.getEmail());

        if (br.hasErrors()) {
            return "RegistrationConfirm";
        }

        if (expiresAt.isBefore(OffsetDateTime.now())) {
            br.rejectValue("code", "error.code", "Срок действия кода истёк. Зарегистрируйтесь заново.");
            return "RegistrationConfirm";
        }

        if (!expectedCode.equals(dto.getCode())) {
            br.rejectValue("code", "error.code", "Неверный код подтверждения");
            return "RegistrationConfirm";
        }

        if (usersRepository.existsByEmailIgnoreCase(pendingForm.getEmail())) {
            br.rejectValue("email", "error.email", "Пользователь с такой почтой уже существует");
            return "RegistrationConfirm";
        }

        try {
            registrationService.register(pendingForm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "RegistrationConfirm";
        }

        clearStudentRegistrationSession(session);
        return "redirect:/LoginPage?registered=true";
    }
    private String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private void clearStudentRegistrationSession(HttpSession session) {
        session.removeAttribute(SESSION_PENDING_STUDENT_FORM);
        session.removeAttribute(SESSION_STUDENT_REG_CODE);
        session.removeAttribute(SESSION_STUDENT_REG_CODE_EXPIRES);
    }




}
