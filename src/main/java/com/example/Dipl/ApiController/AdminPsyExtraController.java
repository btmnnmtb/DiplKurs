package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.AdminPsyExtraDto;
import com.example.Dipl.repository.PsyDocumentRepository;
import com.example.Dipl.repository.PsyProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AdminPsyExtraController {

    private final PsyProfileRepository psyProfileRepository;
    private final PsyDocumentRepository psyDocumentRepository;

    @GetMapping(value = "/admin/psychologists/{userId}/extra", produces = MediaType.APPLICATION_JSON_VALUE)
    public AdminPsyExtraDto extra(@PathVariable Integer userId) {

        var profileOpt = psyProfileRepository.findByUserId(userId);

        var workExp = profileOpt.map(p -> p.getWorkExperience()).orElse(null);
        var eduId   = profileOpt.map(p -> p.getEducation() != null ? p.getEducation().getId() : null).orElse(null);
        var eduName = profileOpt.map(p -> p.getEducation() != null ? p.getEducation().getName() : null).orElse(null);

        List<AdminPsyExtraDto.DocItem> docs = psyDocumentRepository
                .findByPsyUser_IdOrderByUploadedAtDesc(userId)
                .stream()
                .map(d -> {
                    Integer docId = d.getId();

                    String typeName = "Документ";
                    Integer fileId = null;


                     if (d.getDocType() != null) typeName = d.getDocType().getDocTypeName();


                    if (d.getFile() != null) fileId = d.getFile().getId();

                    String fileUrl = (fileId != null) ? ("/api/files/" + fileId) : null;

                    return new AdminPsyExtraDto.DocItem(docId, typeName, fileId, fileUrl);
                })
                .toList();

        return new AdminPsyExtraDto(workExp, eduId, eduName, docs);
    }
}
