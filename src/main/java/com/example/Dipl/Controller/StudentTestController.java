package com.example.Dipl.Controller;

import com.example.Dipl.model.Test;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.TestRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class StudentTestController {

    private final TestRepository testRepository;
    private final UsersRepository usersRepository;

    @GetMapping("/tests")
    public String publicTests(Model model, Authentication authentication) {

        Users users = usersRepository.findByEmail(authentication.getName()).orElseThrow();

        String role = null;
        String displayName = users.getName();
        String avatarUrl = users.getAvatarFile() == null
                ? null
                : "/api/files/" + users.getAvatarFile().getId();

        if (users.getRole_id() != null && users.getRole_id().getRoleName() != null) {
            role = users.getRole_id().getRoleName().trim();
        }

        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);

        var publicTests = testRepository.findAllByVisibility_NameVisibilityOrderByCreatedAtDesc("PUBLIC");
        var assignedTests = testRepository.findAssignedForStudent(users.getId());
        List<Test> tests = new ArrayList<>();
        tests.addAll(publicTests);
        tests.addAll(assignedTests);
        tests.sort((a,b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        model.addAttribute("tests", tests);

        return "TestForStudent";
    }

}