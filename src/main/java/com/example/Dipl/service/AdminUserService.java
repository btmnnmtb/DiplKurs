package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.AdminUpdatePsychologistDto;
import com.example.Dipl.model.Education;
import com.example.Dipl.model.PsyProfile;
import com.example.Dipl.model.Users;
import com.example.Dipl.model.UsersStatus;
import com.example.Dipl.repository.EducationRepository;
import com.example.Dipl.repository.PsyProfileRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UsersRepository usersRepository;
    private final UsersStatusRepository usersStatusRepository;
    private final PsyProfileRepository psyProfileRepository;
    private final EducationRepository educationRepository;

    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void updateUserStatus(Integer userId, Integer statusId){
        Users u = usersRepository.findById(userId).orElseThrow();
        UsersStatus st = usersStatusRepository.findById(statusId).orElseThrow();
        u.setStatus_id(st);
        usersRepository.save(u);
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void updatePsychologist(AdminUpdatePsychologistDto form){
        Users u = usersRepository.findById(form.userId()).orElseThrow();

        // страховка: редактируем только психолога
        String role = (u.getRole_id()!=null) ? u.getRole_id().getRoleName().trim() : "";
        if(!"Психолог".equals(role)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Редактировать можно только психологов");
        }

        u.setName(form.name());
        u.setSurname(form.surname());
        u.setMidlename(form.midlename());
        u.setAge(form.age());
        u.setPhone(form.phone());

        UsersStatus st = usersStatusRepository.findById(form.userStatusId()).orElseThrow();
        u.setStatus_id(st);

        usersRepository.save(u);

        PsyProfile pp = psyProfileRepository.findById(u.getId())
                .orElseGet(() -> {
                    PsyProfile p = new PsyProfile();
                    p.setUser(usersRepository.getReferenceById(u.getId()));
                    return p;
                });

        pp.setWorkExperience(form.workExperience());

        if(form.educationId() == null){
            pp.setEducation(null);
        } else {
            Education edu = educationRepository.findById(form.educationId()).orElseThrow();
            pp.setEducation(edu);
        }

        psyProfileRepository.save(pp);
    }
}
