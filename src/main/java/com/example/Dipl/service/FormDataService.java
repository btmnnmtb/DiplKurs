package com.example.Dipl.service;

import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.model.FormData;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.FormDataRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class FormDataService {

    private final FormDataRepository formDataRepository;
    private final UsersRepository usersRepository;

    public FormDataDto getOrEmpty(String email) {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return formDataRepository.findTopByUsersOrderByIdDesc(user)
                .map(this::toDto)
                .orElseGet(FormDataDto::empty);
    }

    public boolean hasFormData(String email) {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return formDataRepository.existsByUsers(user);
    }

    @Transactional
    public void saveOrUpdateFormData(FormDataDto dto, String email) {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        FormData fd = formDataRepository.findTopByUsersOrderByIdDesc(user)
                .orElseGet(() -> FormData.builder().users(user).build());

        fd.setProblems(dto.usersProblems());
        fd.setProblemDuration(dto.problemDuration());
        fd.setImpactStudy(dto.impactStudy());
        fd.setImpactSleep(dto.impactSleep());

        formDataRepository.save(fd);
    }

    private FormDataDto toDto(FormData fd) {
        return new FormDataDto(
                fd.getProblems(),
                fd.getProblemDuration(),
                fd.getImpactStudy(),
                fd.getImpactSleep()
        );
    }
}
