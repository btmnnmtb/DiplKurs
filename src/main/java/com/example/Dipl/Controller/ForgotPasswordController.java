package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.ForgotPasswordDto;
import com.example.Dipl.DTOModel.ResetPasswordDto;
import com.example.Dipl.service.PasswordResetService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final PasswordResetService passwordResetService;

    @GetMapping("/ForgotPassword")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("forgotPasswordDto", new ForgotPasswordDto());
        return "ForgotPassword";
    }

    @PostMapping("/ForgotPassword")
    public String sendCode(@Valid @ModelAttribute("forgotPasswordDto") ForgotPasswordDto dto,
                           BindingResult bindingResult,
                           Model model,
                           HttpSession session) {

        if (bindingResult.hasErrors()) {
            return "ForgotPassword";
        }

        passwordResetService.sendCode(dto.getEmail());

        session.setAttribute("resetEmail", dto.getEmail());

        ResetPasswordDto resetPasswordDto = new ResetPasswordDto();
        resetPasswordDto.setEmail(dto.getEmail());

        model.addAttribute("resetPasswordDto", resetPasswordDto);
        model.addAttribute("success", "Если аккаунт с таким email существует, код отправлен на почту.");
        return "ResetPassword";
    }

    @GetMapping("/ResetPassword")
    public String resetPasswordPage(Model model, HttpSession session) {
        String email = (String) session.getAttribute("resetEmail");

        if (email == null || email.isBlank()) {
            model.addAttribute("error", "Сначала укажите email для восстановления пароля");
            model.addAttribute("forgotPasswordDto", new ForgotPasswordDto());
            return "ForgotPassword";
        }

        ResetPasswordDto dto = new ResetPasswordDto();
        dto.setEmail(email);

        model.addAttribute("resetPasswordDto", dto);
        return "ResetPassword";
    }

    @PostMapping("/ResetPassword")
    public String resetPassword(@Valid @ModelAttribute("resetPasswordDto") ResetPasswordDto dto,
                                BindingResult bindingResult,
                                Model model,
                                HttpSession session) {

        String email = (String) session.getAttribute("resetEmail");

        if (email == null || email.isBlank()) {
            model.addAttribute("error", "Сначала укажите email для восстановления пароля");
            model.addAttribute("forgotPasswordDto", new ForgotPasswordDto());
            return "ForgotPassword";
        }

        dto.setEmail(email);

        if (!Objects.equals(dto.getNewPassword(), dto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Пароли не совпадают");
        }

        if (bindingResult.hasErrors()) {
            return "ResetPassword";
        }

        boolean success = passwordResetService.resetPassword(
                dto.getEmail(),
                dto.getCode(),
                dto.getNewPassword()
        );

        if (!success) {
            bindingResult.rejectValue("code", "error.code", "Неверный или просроченный код");
            return "ResetPassword";
        }

        session.removeAttribute("resetEmail");
        return "redirect:/LoginPage?resetSuccess=true";
    }
}