package com.example.Dipl.service;
import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.model.Complaint;
import com.example.Dipl.repository.ComplaintRepository;
import com.example.Dipl.repository.RegistrationRepostory;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final UsersRepository usersRepository;
    private final RegistrationRepostory registrationRepo;
    private final ComplaintRepository complaintRepository;
    @Audit(action = AuditAction.CREATE)
    @Transactional
    public void createComplaintForRecord(String authorEmail, Integer recordId, String text){

        var author = usersRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));

        var rec = registrationRepo.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));

        if (rec.getSlot() == null || rec.getSlot().getPsychologist() == null
                || !rec.getSlot().getPsychologist().getId().equals(author.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа");
        }

        var student = rec.getStudent();
        if(student == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент не найден");
        }

        var c = Complaint.builder()
                .author(author)
                .target(student)
                .complaintText(text)
                .build();

        complaintRepository.save(c);
    }
}
