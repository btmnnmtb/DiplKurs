package com.example.Dipl.Controller;

import com.example.Dipl.model.UsersStatus;
import com.example.Dipl.repository.RolesRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import com.example.Dipl.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.Dipl.DTOModel.StudentRegisterRequest;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class RegistrationPage {
    public final RolesRepository rolesRepository;
    public final UsersRepository usersRepository;
    public final UsersStatusRepository usersStatusRepository;
    public final RegistrationService registrationService;

    @GetMapping("/RegistrationPage")
    public String registrationPage(Model model) {
        model.addAttribute("form", new StudentRegisterRequest());
        return "RegistrationPage";
    }
    @PostMapping("/RegistrationPage")
    public String registration(
            @Valid @ModelAttribute("form") StudentRegisterRequest form,
            BindingResult br,
            Model model
    ) {
        if (br.hasErrors()) {
            return "RegistrationPage";
        }

        try {
            registrationService.register(form);
            return "redirect:/LoginPage?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "RegistrationPage";
        }
    }



}
