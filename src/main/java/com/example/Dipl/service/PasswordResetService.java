package com.example.Dipl.service;

import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public void sendCode(String email) {
        email = normalizeEmail(email);

        Optional<Users> optionalUser = usersRepository.findByEmail(email);

        // Не показываем, есть ли такой email
        if (optionalUser.isEmpty()) {
            return;
        }

        Users user = optionalUser.get();
        String code = generateCode();

        user.setResetCode(code);
        user.setResetCodeExpiresAt(OffsetDateTime.now().plusMinutes(10));
        usersRepository.save(user);

        String targetEmail = user.getEmail();
        String targetCode = code;

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                CompletableFuture.runAsync(() -> {
                    try {
                        emailService.sendResetCode(targetEmail, targetCode);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });
    }

    @Transactional
    public boolean resetPassword(String email, String code, String newPassword) {
        email = normalizeEmail(email);
        code = normalizeCode(code);

        Optional<Users> optionalUser = usersRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return false;
        }

        Users user = optionalUser.get();

        if (user.getResetCode() == null || user.getResetCodeExpiresAt() == null) {
            return false;
        }

        String savedCode = normalizeCode(user.getResetCode());

        if (!savedCode.equals(code)) {
            System.out.println("RESET PASSWORD: код не совпал");
            System.out.println("EMAIL = " + email);
            System.out.println("FROM DB = [" + savedCode + "]");
            System.out.println("FROM FORM = [" + code + "]");
            return false;
        }

        if (user.getResetCodeExpiresAt().isBefore(OffsetDateTime.now())) {
            System.out.println("RESET PASSWORD: код просрочен");
            System.out.println("EXPIRES AT = " + user.getResetCodeExpiresAt());
            System.out.println("NOW = " + OffsetDateTime.now());
            return false;
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetCode(null);
        user.setResetCodeExpiresAt(null);

        usersRepository.save(user);
        return true;
    }

    private String generateCode() {
        int number = 100000 + new Random().nextInt(900000);
        return String.valueOf(number);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizeCode(String code) {
        return code == null ? null : code.trim();
    }
}