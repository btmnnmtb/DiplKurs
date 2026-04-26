package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.ChangePasswordDto;
import com.example.Dipl.DTOModel.UpdateProfileDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.DocTypeRepository;
import com.example.Dipl.repository.EducationRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UsersRepository usersRepository;
    private final DocTypeRepository  docTypeRepository;
    private final EducationRepository educationRepository;

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/LoginPage";
        }


        String email = authentication.getName();
        Users user = usersRepository.findByEmail(email).orElse(null);
        if (user == null) return "redirect:/LoginPage";
        boolean isPsychologist = "Психолог".equals(
                user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : ""
        );

        model.addAttribute("roles", user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "Гость");
        model.addAttribute("username", user.getName());

        String avatarUrl = (user.getAvatarFile() == null) ? null : "/api/files/" + user.getAvatarFile().getId();
        model.addAttribute("avatarUrl", avatarUrl);

        String fullName = String.join(" ",
                safe(user.getSurname()),
                safe(user.getName()),
                safe(user.getMidlename())
        ).trim();
        if (fullName.isBlank()) fullName = "Профиль";
        model.addAttribute("fullName", fullName);

        model.addAttribute("user", user);
        model.addAttribute("isPsychologist", isPsychologist);

        if (isPsychologist) {
            model.addAttribute("psyProfile", profileService.getOrCreatePsyProfile(user.getId()));
            model.addAttribute("psyDocs", profileService.getPsyDocuments(user.getId()));
            model.addAttribute("docTypes", profileService.getDocTypes());
            model.addAttribute("education", educationRepository.findAll());
        }

        return "profile";
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }


    @PostMapping("/profile/update")
    public String updateProfile(Authentication authentication,
                                @Valid UpdateProfileDto form,
                                BindingResult br,
                                RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("msg", "Проверьте корректность данных.");
            return "redirect:/profile";
        }

        profileService.updateProfile(authentication.getName(), form);
        ra.addFlashAttribute("msg", "Профиль сохранён");
        return "redirect:/profile";
    }

    @PostMapping("/profile/avatar")
    public Object uploadAvatar(Authentication authentication,
                               @RequestParam("file") MultipartFile file,
                               RedirectAttributes ra,
                               @RequestHeader(value = "X-Requested-With", required = false) String requestedWith) {

        boolean isFetch = "fetch".equalsIgnoreCase(requestedWith);

        try {
            profileService.updateAvatar(authentication.getName(), file);

            Users u = usersRepository.findByEmail(authentication.getName()).orElseThrow();
            String avatarUrl = (u.getAvatarFile() == null) ? "" : ("/api/files/" + u.getAvatarFile().getId());

            if (isFetch) {
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_PLAIN)
                        .body(avatarUrl);
            }

            ra.addFlashAttribute("msg", "Аватар обновлён");
            return "redirect:/profile";

        } catch (ResponseStatusException e) {
            String msg = e.getReason() != null ? e.getReason() : "Ошибка загрузки";

            if (isFetch) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body(msg);
            }

            ra.addFlashAttribute("msg", msg);
            return "redirect:/profile";
        }

    }
    @PostMapping("/profile/psy-docs/upload")
    public String uploadPsyDoc(Authentication auth,
                               @RequestParam("docTypeId") Integer docTypeId,
                               @RequestParam("file") MultipartFile file,
                               RedirectAttributes ra) {

        Users u = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        String role = u.getRole_id() != null ? u.getRole_id().getRoleName().trim() : "";
        if (!"Психолог".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        try {
            profileService.addPsyDocument(u.getId(), docTypeId, file);
            ra.addFlashAttribute("psyDocMsg", "Документ загружен");
        } catch (ResponseStatusException e) {
            ra.addFlashAttribute("psyDocMsg", e.getReason());
        } catch (Exception e) {
            ra.addFlashAttribute("psyDocMsg", "Ошибка: " + e.getMessage());
        }

        return "redirect:/profile";
    }

    @PostMapping("/profile/psy-docs/delete")
    public String deletePsyDoc(Authentication auth,
                               @RequestParam("docId") Integer docId,
                               RedirectAttributes ra) {

        Users u = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        String role = u.getRole_id() != null ? u.getRole_id().getRoleName().trim() : "";
        if (!"Психолог".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        profileService.deletePsyDocument(u.getId(), docId);
        ra.addFlashAttribute("psyDocMsg", "Документ удалён");
        return "redirect:/profile";
    }
    @GetMapping("/profile/change-password")
    public String changePasswordPage(Model model) {
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        return "ChangePassword";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@ModelAttribute ChangePasswordDto dto,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            profileService.changePassword(auth.getName(), dto);
            redirectAttributes.addFlashAttribute("success", "Пароль успешно изменён");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile/change-password";
    }
}



