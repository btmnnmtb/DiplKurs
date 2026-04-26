package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.model.LibraryComplaint;
import com.example.Dipl.model.PsyLibrary;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.LibraryComplaintRepository;
import com.example.Dipl.repository.PsyLibraryRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class LibraryComplaintService {

    private final LibraryComplaintRepository complaintRepo;
    private final PsyLibraryRepository libraryRepo;
    private final UsersRepository usersRepo;
    @Audit(action = AuditAction.CREATE)
    @Transactional
    public void createComplaint(Integer libraryId, String authorEmail, String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Текст жалобы пустой");
        }
        String normalized = text.trim();
        if (normalized.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Слишком длинная жалоба (макс. 2000)");
        }

        Users author = usersRepo.findByEmail(authorEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        String role = author.getRole_id().getRoleName().trim();


        PsyLibrary post = libraryRepo.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        // необязательно: защита от дублей
        if (complaintRepo.existsByLibraryIdAndAuthorId(libraryId, author.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Вы уже отправляли жалобу на эту публикацию");
        }

        LibraryComplaint c = new LibraryComplaint();
        c.setLibrary(post);
        c.setAuthor(author);
        c.setComplaintText(normalized);

        complaintRepo.save(c);
    }
    @Transactional(readOnly = true)
    public boolean hasComplaint(Integer libraryId, String authorEmail) {
        Users author = usersRepo.findByEmail(authorEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        return complaintRepo.existsByLibraryIdAndAuthorId(libraryId, author.getId());
    }
    @Transactional
    public void resolve(Integer idComplaint) {
        LibraryComplaint c = complaintRepo.findById(idComplaint)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Жалоба не найдена"));

        if (c.getResolvedAt() != null) {
            return; // уже решена
        }

        c.setResolvedAt(OffsetDateTime.now());
        complaintRepo.save(c);
    }
}
