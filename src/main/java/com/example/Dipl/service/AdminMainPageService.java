package com.example.Dipl.service;

import com.example.Dipl.DTOModel.AdminDashboardDto;
import com.example.Dipl.DTOModel.ComplaintViewDto;
import com.example.Dipl.DTOModel.UserShortDto;
import com.example.Dipl.model.Logs;
import com.example.Dipl.repository.LibraryComplaintRepository;
import com.example.Dipl.repository.LogsRepository;
import com.example.Dipl.repository.PsyLibraryRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminMainPageService {

    private final PsyLibraryRepository psyLibraryRepository;
    private final LibraryComplaintRepository libraryComplaintRepository;
    private final UsersRepository usersRepository;
    private final LogsRepository logsRepository;
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");


    public AdminDashboardDto getDashboard() {

        long postsCount = psyLibraryRepository.count();


        long complaintsTotal = libraryComplaintRepository.count();
        long complaintsOpen  = libraryComplaintRepository.countByResolvedAtIsNull();

        String PENDING = "На рассмотрении";

        long pendingCount =
                usersRepository.countPendingPsychologists(PENDING);
        var lastComplaints = libraryComplaintRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(c -> new ComplaintViewDto(
                        c.getId(),
                        c.getComplaintText(),
                        c.getCreatedAt(),
                        c.getResolvedAt(),

                        c.getAuthor() != null ? c.getAuthor().getName() : null,
                        c.getAuthor() != null ? c.getAuthor().getSurname() : null,
                        c.getAuthor() != null ? c.getAuthor().getEmail() : null,

                        c.getLibrary() != null ? c.getLibrary().getTitle() : null
                ))
                .toList();


        var pendingPsychologists = usersRepository
                .findTop10PendingPsychologists(PENDING)
                .stream()
                .map(u -> new UserShortDto(
                        u.getId(),
                        u.getName(),
                        u.getSurname(),
                        u.getEmail(),
                        u.getAge(),
                        u.getPhone()
                ))
                .toList();

        return AdminDashboardDto.builder()
                .postsCount(postsCount)
                .complaintsTotal(complaintsTotal)
                .complaintsOpen(complaintsOpen)
                .pendingPsychologistsCount(pendingCount)
                .lastComplaints(lastComplaints)
                .pendingPsychologists(pendingPsychologists)
                .build();
    }
    @Transactional(readOnly = true)
    public List<Logs> latest(int limit) {
        return logsRepository.findLatestWithRefs(PageRequest.of(0, limit));
    }
}
