package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.RolesRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class PsyMainPageController {

    private final UsersRepository usersRepository;
    private final RolesRepository rolesRepository;

    @GetMapping("/psyMainPage")
    public String mainPage(Model model, Authentication authentication) {

        String displayName = null;
        String avatarUrl = null;
        String roleName = null;

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            if (user != null) {
                displayName = user.getName();

                if (user.getRole_id() != null) {
                    roleName = user.getRole_id().getRoleName().trim();
                }

                if (user.getAvatarFile() != null) {
                    avatarUrl = "/api/files/" + user.getAvatarFile().getId();
                }
            }
        }

        model.addAttribute("roles", roleName);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);

        return "PsyMain";
    }
}