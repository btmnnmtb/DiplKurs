package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.LoginRequest;
import com.example.Dipl.DTOModel.PasswordResetConfirmRequest;
import com.example.Dipl.DTOModel.PasswordResetEmailRequest;
import com.example.Dipl.DTOModel.StudentRegisterRequest;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.PasswordResetService;
import com.example.Dipl.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile/auth")
@RequiredArgsConstructor
public class MobileAuthController {

    private final AuthenticationManager authenticationManager;
    private final UsersRepository usersRepository;
    private final RegistrationService registrationService;
    private final PasswordResetService passwordResetService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    @PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            Users user = usersRepository.findByEmail(request.getEmail())
                    .orElseThrow();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("message", "Успешный вход");
            response.put("userId", user.getId());
            response.put("fullName", user.getSurname() + " " + user.getName());
            response.put("role", user.getRole_id().getRoleName().trim());
            response.put("isPsychologist",
                    "Психолог".equalsIgnoreCase(user.getRole_id().getRoleName().trim()));

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of(
                            "success", false,
                            "message", "Неверный email или пароль"
                    )
            );
        }
    }

    @PostMapping(value = "/register", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(@Valid @RequestBody StudentRegisterRequest request,
                                      BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage() != null
                            ? error.getDefaultMessage()
                            : "Ошибка валидации")
                    .findFirst()
                    .orElse("Ошибка валидации");

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", message
                    )
            );
        }

        try {
            registrationService.register(request);

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "Регистрация прошла успешно"
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage()
                    )
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of(
                            "success", false,
                            "message", "Не удалось зарегистрироваться"
                    )
            );
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        Users user = usersRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(Map.of(
                "userId", user.getId(),
                "fullName", user.getName(),
                "role", user.getRole_id().getRoleName().trim()
        ));
    }
    @PostMapping(value = "/forgot-password/send-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> sendResetCode(@RequestBody PasswordResetEmailRequest request) {
        String email = request.email() == null ? "" : request.email().trim();

        if (email.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", "Введите email"
                    )
            );
        }

        passwordResetService.sendCode(email);

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "Если аккаунт существует, код отправлен на email"
                )
        );
    }

    @PostMapping(value = "/forgot-password/reset", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> resetPassword(@RequestBody PasswordResetConfirmRequest request) {
        String email = request.email() == null ? "" : request.email().trim();
        String code = request.code() == null ? "" : request.code().trim();
        String newPassword = request.newPassword() == null ? "" : request.newPassword();
        String newPasswordRepeat = request.newPasswordRepeat() == null ? "" : request.newPasswordRepeat();

        if (email.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Введите email")
            );
        }

        if (code.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Введите код")
            );
        }

        if (newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Пароль должен содержать минимум 6 символов")
            );
        }

        if (!newPassword.equals(newPasswordRepeat)) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Пароли не совпадают")
            );
        }

        boolean ok = passwordResetService.resetPassword(email, code, newPassword);

        if (!ok) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Неверный код, email или срок действия кода истёк")
            );
        }

        return ResponseEntity.ok(
                Map.of("success", true, "message", "Пароль успешно изменён")
        );
    }
}