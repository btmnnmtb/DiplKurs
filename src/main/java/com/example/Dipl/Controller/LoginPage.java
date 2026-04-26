package com.example.Dipl.Controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class LoginPage {

    @GetMapping("/LoginPage")
    public String loginPage(
            Model model,
            Authentication authentication,
            @RequestParam(value = "registered", required = false) Boolean registered,
            @RequestParam(value = "resetSuccess", required = false) Boolean resetSuccess
    ) {

        List<String> roles = Collections.emptyList();
        String username = null;

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            roles = authentication.getAuthorities()
                    .stream()
                    .map(a -> a.getAuthority())
                    .toList();

            username = authentication.getName();
        }

        if (Boolean.TRUE.equals(registered)) {
            model.addAttribute("success", "Регистрация успешно подтверждена. Теперь войдите в аккаунт.");
        }

        if (Boolean.TRUE.equals(resetSuccess)) {
            model.addAttribute("success", "Пароль успешно изменён. Теперь войдите с новым паролем.");
        }

        model.addAttribute("role", roles);
        model.addAttribute("username", username);

        return "LoginPage";
    }
}