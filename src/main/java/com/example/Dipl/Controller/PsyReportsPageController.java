package com.example.Dipl.Controller;

import com.example.Dipl.model.Therapy_reports;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ReportRepository;
import com.example.Dipl.repository.RolesRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PsyReportsPageController {

    private final UsersRepository usersRepository;
    private final RolesRepository rolesRepository;
    private final ReportRepository reportRepository;

    @GetMapping("/psy/reports")
    public String reportsPage(Authentication authentication, Model model) {

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        String email = authentication.getName();
        Users psychologist = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        String displayName = psychologist.getName();
        String roleName = psychologist.getRole_id() != null
                ? psychologist.getRole_id().getRoleName().trim()
                : null;

        String avatarUrl = null;
        if (psychologist.getAvatarFile() != null) {
            avatarUrl = "/api/files/" + psychologist.getAvatarFile().getId();
        }

        List<Therapy_reports> reports = reportRepository.findAllByPsychologistOrderByCreatedAtDesc(psychologist);

        model.addAttribute("role", roleName);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("reports", reports);

        return "psy-reports";
    }
}