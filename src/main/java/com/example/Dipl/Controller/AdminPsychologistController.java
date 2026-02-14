package com.example.Dipl.Controller;

import com.example.Dipl.model.Users;
import com.example.Dipl.model.UsersStatus;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/psychologists")
public class AdminPsychologistController {

    private final UsersRepository usersRepository;
    private final UsersStatusRepository usersStatusRepository;

    @GetMapping("/pending")
    public String pending(Model model, Authentication authentication) {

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
        model.addAttribute("roles", "Администратор");

        var pending = usersRepository
                .findAllByStatus_StatusUsersName("На рассмотрении");

        model.addAttribute("psychologists", pending);

        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);
        return "admin-pending-psychologists";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Integer id) {
        Users user = usersRepository.findById(id)
                .orElseThrow();

        UsersStatus active = usersStatusRepository
                .findByStatusUsersName("Активный")
                .orElseThrow();

        user.setStatus_id(active);
        usersRepository.save(user);

        return "redirect:/admin/psychologists/pending";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Integer id) {
        usersRepository.deleteById(id);
        return "redirect:/admin/psychologists/pending";
    }
}
