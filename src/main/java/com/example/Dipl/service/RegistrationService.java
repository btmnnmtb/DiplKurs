package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.Config.PhoneUtils;
import com.example.Dipl.DTOModel.PsychologistRegisterRequest;
import com.example.Dipl.DTOModel.StudentRegisterRequest;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import com.example.Dipl.model.Locations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final UsersStatusRepository usersStatusRepository;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final RolesRepository rolesRepository;
    private final UsersStatusRepository userStatusRepository;
    private final EducationRepository educationRepository;
    private final PsyProfileRepository  psyProfileRepository;
    private final DocTypeRepository docTypeRepository;
    private final FileStorageService fileStorageService;
    private final PsyDocumentRepository psyDocumentRepository;
    private final LocationsRepository locationsRepository;
    private final AuditLogService auditLogService;
    @Transactional
    public void register(StudentRegisterRequest registerRequest) {
        if (registerRequest.getPassword() == null || !registerRequest.getPassword().equals(registerRequest.getPasswordRepeat())) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }

        String normalizedEmail = registerRequest.getEmail().trim().toLowerCase(Locale.ROOT);

        if (usersRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        Roles studentRole = rolesRepository.findByRoleName("Студент")
                .orElseThrow(() -> new IllegalStateException("Роль 'Студент' не найдена"));

        UsersStatus activeStatus = usersStatusRepository.findByStatusUsersName("Активный")
                .orElseThrow(() -> new IllegalStateException("Статус 'Активный' не найден"));

        Users users = new Users();
        users.setName(registerRequest.getUsersName());
        users.setSurname(registerRequest.getUsersSurname());
        users.setMidlename(registerRequest.getUsersMidlename());
        users.setAge(registerRequest.getUsersAge());
        users.setPhone(PhoneUtils.normalizeRuPhone(registerRequest.getUsersPhone()));
        users.setEmail(normalizedEmail);
        users.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        users.setRole_id(studentRole);
        users.setStatus_id(activeStatus);

        usersRepository.save(users);
        auditLogService.logForEmail(
                users.getEmail(),
                "CREATE",
                "Зарегистрирован новый пользователь: " + users.getEmail()
        );

        
    }
    @Transactional
    public void registerPsychologist(PsychologistRegisterRequest r) {

        if (r.getPassword() == null || !r.getPassword().equals(r.getPasswordRepeat())) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }

        String normalizedEmail = r.getEmail().trim().toLowerCase(Locale.ROOT);

        if (usersRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        if (r.getEducationId() == null) {
            throw new IllegalArgumentException("Выберите образование");
        }

        Roles psyRole = rolesRepository.findByRoleName("Психолог")
                .orElseThrow(() -> new IllegalStateException("Роль 'Психолог' не найдена"));

        UsersStatus pending = usersStatusRepository.findByStatusUsersName("На рассмотрении")
                .orElseThrow(() -> new IllegalStateException("Статус 'На рассмотрении' не найден"));

        Users u = new Users();
        u.setName(r.getUsersName());
        u.setSurname(r.getUsersSurname());
        u.setMidlename(r.getUsersMidlename());
        u.setAge(r.getUsersAge());
        u.setPhone(PhoneUtils.normalizeRuPhone(r.getUsersPhone()));
        u.setEmail(normalizedEmail);
        u.setPasswordHash(passwordEncoder.encode(r.getPassword()));
        u.setRole_id(psyRole);
        u.setStatus_id(pending);

        u = usersRepository.saveAndFlush(u);

        Education edu = educationRepository.findById(r.getEducationId())
                .orElseThrow(() -> new IllegalArgumentException("Образование не найдено"));
        List<Locations> locs = locationsRepository.findAllById(r.getLocationIds());
        if (locs.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Локации не найдены");
        }


        PsyProfile pp = new PsyProfile();
        pp.setUser(u);
        pp.setEducation(edu);
        pp.getLocations().addAll(locs);

        if (r.getWorkExperience() != null) {
            pp.setWorkExperience(new BigDecimal(r.getWorkExperience()));
        }

        psyProfileRepository.save(pp);

        for (var d : r.getDocuments()) {
            if (d == null) continue;
            if (d.getDocTypeId() == null) continue;
            if (d.getFile() == null || d.getFile().isEmpty()) continue;

            DocType type = docTypeRepository.findById(d.getDocTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Неизвестный тип документа"));

            UserFile saved = fileStorageService.save(d.getFile());

            PsyDocument doc = new PsyDocument();
            doc.setPsyUser(u);
            doc.setDocType(type);
            doc.setFile(saved);

            psyDocumentRepository.save(doc);
        }
        String createdEmail = u.getEmail();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                auditLogService.logForEmail(
                        createdEmail,
                        "CREATE",
                        "Зарегистрирован новый психолог: " + createdEmail
                );
            }
        });
    }

}
