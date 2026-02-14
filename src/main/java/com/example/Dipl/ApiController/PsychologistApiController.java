package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.PsychologistDetailsDto;
import com.example.Dipl.model.PsyDocument;
import com.example.Dipl.model.PsyProfile;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.PsyDocumentRepository;
import com.example.Dipl.repository.PsyProfileRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/psychologists")
public class PsychologistApiController {

    private final UsersRepository usersRepository;
    private final PsyProfileRepository psyProfileRepository;
    private final PsyDocumentRepository psyDocumentRepository;

    @GetMapping("/{id}")
    public PsychologistDetailsDto details(@PathVariable Integer id) {

        Users u = usersRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String role = u.getRole_id() != null ? u.getRole_id().getRoleName().trim() : "";
        if (!"Психолог".equals(role)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        PsyProfile pp = psyProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String fullName = (safe(u.getSurname()) + " " + safe(u.getName()) + " " + safe(u.getMidlename())).trim();
        if (fullName.isBlank()) fullName = "Психолог";

        String avatarUrl = (u.getAvatarFile() == null) ? null : ("/api/files/" + u.getAvatarFile().getId());

        List<PsyDocument> docs = psyDocumentRepository.findByPsyUser_IdOrderByUploadedAtDesc(id);

        List<PsychologistDetailsDto.PsyDocDto> docDtos = docs.stream().map(d ->
                new PsychologistDetailsDto.PsyDocDto(
                        d.getId(),
                        d.getDocType() != null ? d.getDocType().getDocTypeName() : "Документ",
                        d.getFile() != null ? ("/api/files/" + d.getFile().getId()) : null
                )
        ).toList();

        return new PsychologistDetailsDto(
                u.getId(),
                fullName,
                u.getAge(),
                u.getEmail(),
                u.getPhone(),
                avatarUrl,
                pp.getWorkExperience(),
                pp.getEducation() != null ? pp.getEducation().getName() : null,
                docDtos
        );
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }
}