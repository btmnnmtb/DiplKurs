package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.PsyDocUploadDto;
import com.example.Dipl.DTOModel.PsychologistRegisterRequest;
import com.example.Dipl.repository.DocTypeRepository;
import com.example.Dipl.repository.EducationRepository;
import com.example.Dipl.repository.LocationsRepository;
import com.example.Dipl.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class PsyRegPageController {
    private final EducationRepository educationRepository;
    private final DocTypeRepository docTypeRepository;
    private final RegistrationService registrationService;
    private final LocationsRepository locationsRepository;

    @GetMapping("/PsyRegPage")
    public String psyRegPage(Model model) {
        PsychologistRegisterRequest form = new PsychologistRegisterRequest();
        form.getDocuments().add(new PsyDocUploadDto());

        model.addAttribute("form", form);
        model.addAttribute("education", educationRepository.findAll());
        model.addAttribute("docTypes", docTypeRepository.findAllByOrderByDocTypeNameAsc());
        model.addAttribute("location", locationsRepository.findAll());
        return "PsyRegPage";
    }

    @PostMapping("/RegistrationPsychologist")
    public String regPsychologist(
            @Valid @ModelAttribute("form") PsychologistRegisterRequest form,
            BindingResult br,
            Model model
    ) {
        model.addAttribute("education", educationRepository.findAll());
        model.addAttribute("docTypes", docTypeRepository.findAllByOrderByDocTypeNameAsc());
        model.addAttribute("location", locationsRepository.findAll());

        if (br.hasErrors()) {
            br.getAllErrors().forEach(e -> System.out.println("VALIDATION: " + e));
            return "PsyRegPage";
        }

        try {
            registrationService.registerPsychologist(form);
            model.addAttribute("success", "Заявка отправлена на рассмотрение");
            return "PsyRegPage";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "PsyRegPage";
        }

    }

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "privacy-policy";
    }
}