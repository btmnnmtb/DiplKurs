package com.example.Dipl.service;

import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class VideoAccessService {

    private final RegistrationRepostory registrationRepostory;
    private final UsersRepository usersRepository;

    @Transactional(readOnly = true)
    public Registration getAllowedRegistration(Integer registrationId, String email) {
        Users currentUser = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        Registration reg = registrationRepostory.findByIdForVideo(registrationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        Users student = reg.getStudent();
        Users psychologist = reg.getSlot().getPsychologist();

        boolean allowed = currentUser.getId().equals(student.getId())
                || currentUser.getId().equals(psychologist.getId());

        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к видеочату");
        }

        String locationName = reg.getLocation().getName();
        if (!"Видеочат".equalsIgnoreCase(locationName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Для этой записи видеочат не предусмотрен");
        }

        String statusName = reg.getStatus().getName();
        if ("Отменен".equalsIgnoreCase(statusName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Запись отменена");
        }

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startAt = reg.getSlot().getStartAt();
        OffsetDateTime endAt = reg.getSlot().getEndAt();

        if (now.isBefore(startAt) || !now.isBefore(endAt)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
            "Видеочат доступен только во время консультации"
                );
            }

        return reg;
    }
}