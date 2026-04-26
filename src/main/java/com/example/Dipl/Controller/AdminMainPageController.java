package com.example.Dipl.Controller;

import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.AdminMainPageService;
import com.example.Dipl.service.DatabaseBackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminMainPageController {

    private final UsersRepository usersRepository;
    private final AdminMainPageService adminMainPageService;
    private final DatabaseBackupService databaseBackupService;


    @GetMapping
    public String adminPage(Model model, Authentication authentication) {

        model.addAttribute("dash", adminMainPageService.getDashboard());
        model.addAttribute("logs", adminMainPageService.latest(30));

        String role = null;
        String displayName = null;
        String avatarUrl = null;

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            if (user != null) {
                displayName = user.getName();
                if (user.getRole_id() != null) {
                    role = user.getRole_id().getRoleName() != null
                            ? user.getRole_id().getRoleName().trim()
                            : null;
                }
                if (user.getAvatarFile() != null) {
                    avatarUrl = "/api/files/" + user.getAvatarFile().getId();
                }
            }
        }

        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);

        return "AdminMainPage";
    }



}
