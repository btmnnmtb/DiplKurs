package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.*;
import com.example.Dipl.model.PsyDocument;
import com.example.Dipl.model.PsyProfile;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.EducationRepository;
import com.example.Dipl.repository.PsyProfileRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import com.example.Dipl.service.AdminUserService;
import com.example.Dipl.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AdminusersPageController {
    private final UsersRepository usersRepository;
    private final ProfileService profileService;
    private final UsersStatusRepository usersStatusRepository;
    private final EducationRepository educationRepository;
    private final PsyProfileRepository psyProfileRepository;
    private final AdminUserService adminUserService;

    @GetMapping("/admin/adminusers")
    public String adminUserPage(Model model , Authentication authentication){
        String role = null;
        String displayName = null;
        String avatarUrl = null;

        if(authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();
            Users user = usersRepository.findByEmail(email).orElse(null);

            if (user != null) {
                displayName = user.getName();
                if (user.getRole_id() != null) {
                    role = user.getRole_id().getRoleName().trim();
                }
                if (user.getAvatarFile() != null) {
                    avatarUrl = "/api/files/" + user.getAvatarFile().getId();
                }
            }
        }
        model.addAttribute("roles", role);
        model.addAttribute("displayName", displayName);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("users", usersRepository.findAll());
        model.addAttribute("allStatuses", usersStatusRepository.findAll());
        model.addAttribute("education", educationRepository.findAll());
        return "adminusers";

    }
    @GetMapping("/admin/psychologists/{id}/extra")
    @ResponseBody
    public Map<String,Object> psyExtra(@PathVariable Integer id){
        var pp = psyProfileRepository.findById(id).orElse(null);
        return Map.of(
                "workExperience", pp != null ? pp.getWorkExperience() : null,
                "educationId", (pp != null && pp.getEducation()!=null) ? pp.getEducation().getId() : null
        );
    }

    @PostMapping("/admin/users/update")
    public String updatePsychologist(@ModelAttribute @Valid AdminUpdatePsychologistDto form,
                                     BindingResult br,
                                     RedirectAttributes ra){
        if(br.hasErrors()){
            ra.addFlashAttribute("error","Проверьте поля");
            return "redirect:/admin/adminusers";
        }
        adminUserService.updatePsychologist(form);
        ra.addFlashAttribute("msg","Сохранено");
        return "redirect:/admin/adminusers";
    }

    @PostMapping("/admin/users/status")
    public String updateStatus(@ModelAttribute @Valid AdminUpdateStatusDto form,
                               BindingResult br,
                               RedirectAttributes ra){
        if(br.hasErrors()){
            ra.addFlashAttribute("error","Проверьте поля");
            return "redirect:/admin/adminusers";
        }
        adminUserService.updateUserStatus(form.userId(), form.userStatusId());
        ra.addFlashAttribute("msg","Статус обновлён");
        return "redirect:/admin/adminusers";
    }

}




