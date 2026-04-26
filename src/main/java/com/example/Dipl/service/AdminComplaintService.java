package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.ComplaintsDashboard;
import com.example.Dipl.model.Complaint;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ComplaintRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.repository.UsersStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class AdminComplaintService {

    private final UsersRepository usersRepository;
    private final ComplaintRepository complaintRepository;
    private final UsersStatusRepository usersStatusRepository;


    public ComplaintsDashboard getComplaintsDashboard() {

        List<Users> targets = complaintRepository.findTargetsWithComplaints()
                .stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .toList();

        if (targets.isEmpty()) {
            return new ComplaintsDashboard(List.of(), Map.of(), Map.of());
        }

        List<Integer> ids = targets.stream().map(Users::getId).toList();
        List<Complaint> all = complaintRepository.findAllByTargetIds(ids);

        Map<Integer, List<Complaint>> byTarget = all.stream()
                .collect(Collectors.groupingBy(c -> c.getTarget().getId(), LinkedHashMap::new, Collectors.toList()));

        Map<Integer, Long> counts = all.stream()
                .collect(Collectors.groupingBy(c -> c.getTarget().getId(), Collectors.counting()));

        return new ComplaintsDashboard(targets, byTarget, counts);
    }

    @Audit(action = AuditAction.BLOCK)
    @Transactional
    public void blockStudent(Integer studentId) {
        Users student = usersRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Студент не найден"));

        var blockedStatus = usersStatusRepository.findByStatusUsersName("Заблокирован")
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND,
                        "Статус 'Заблокирован' не найден в таблице UsersStatus"));

        student.setStatus_id(blockedStatus);
        usersRepository.save(student);
    }
    @Audit(action = AuditAction.UNBLOCK)
    @Transactional
    public void unblockStudent(Integer studentId) {
        Users student = usersRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Студент не найден"));

        var unblockedStatus = usersStatusRepository.findByStatusUsersName("Активный")
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND,
                        "Статус 'Активный' не найден в таблице UsersStatus"));

        student.setStatus_id(unblockedStatus);
        usersRepository.save(student);
    }
}