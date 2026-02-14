package com.example.Dipl.Controller;

import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.AdminComplaintService;
import com.example.Dipl.service.FormDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminComplaintsController {

    private final AdminComplaintService adminComplaintService;
    private final UsersRepository usersRepository;

    @GetMapping("/student-complaints")
    public String complaintsDashboard(Model model, Authentication authentication) {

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
                if (user.getRole_id() != null) role = user.getRole_id().getRoleName().trim();
                if (user.getAvatarFile() != null) avatarUrl = "/api/files/" + user.getAvatarFile().getId();
            }
        }

        model.addAttribute("roles", role);
        model.addAttribute("username", displayName);
        model.addAttribute("avatarUrl", avatarUrl);

        var dashboard = adminComplaintService.getComplaintsDashboard();
        model.addAttribute("targets", dashboard.getTargets());
        model.addAttribute("complaintsByTargetId", dashboard.getComplaintsByTargetId());
        model.addAttribute("countsByTargetId", dashboard.getCountsByTargetId());

        return "adminStudentComplaints";
    }
    @PostMapping("/students/{studentId}/block")
    public String blockStudent(@PathVariable Integer studentId) {
        adminComplaintService.blockStudent(studentId);
        return "redirect:/admin/student-complaints?blocked=1";
    }
    @PostMapping("/students/{studentId}/unblock")
    public String unblockStudent(@PathVariable Integer studentId) {
        adminComplaintService.unblockStudent(studentId);
        return "redirect:/admin/student-complaints?unblocked=1";
    }
}
