package com.example.Dipl.ApiController;

import com.example.Dipl.model.LibraryComplaint;
import com.example.Dipl.model.PsyLibrary;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.PsyLibraryRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.LibraryComplaintService;
import com.example.Dipl.service.PsyLibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/library")
public class MobileLibraryController {

    private final PsyLibraryRepository libraryRepo;
    private final UsersRepository usersRepository;
    private final PsyLibraryService psyLibraryService;
    private final LibraryComplaintService libraryComplaintService;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    private static final DateTimeFormatter LOCAL_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final DateTimeFormatter OFFSET_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @GetMapping
    @Transactional(readOnly = true)
    public MobileLibraryPageResponse list(Authentication auth) {
        Users current = requireUser(auth);

        String role = roleOf(current);
        boolean isAdmin = isAdmin(role);
        boolean isStudent = isStudent(role);
        boolean isPsychologist = isPsychologist(role);

        List<PsyLibrary> posts;
        if (isAdmin) {
            posts = libraryRepo.findAllForAdmin();
        } else if (isPsychologist) {
            posts = libraryRepo.findAllByUser_IdOrderByCreatedAtDesc(current.getId());
        } else {
            posts = libraryRepo.findAllByOrderByCreatedAtDesc();
        }

        List<MobileLibraryPostResponse> postDtos = posts.stream()
                .map(post -> toPostDto(post, current, role, isAdmin, isStudent))
                .toList();

        return new MobileLibraryPageResponse(
                role,
                isAdmin,
                isStudent,
                isPsychologist,
                postDtos
        );
    }

    @GetMapping("/{id}/complaint/check")
    public Map<String, Object> checkComplaint(@PathVariable Integer id, Authentication auth) {
        requireUser(auth);
        boolean exists = libraryComplaintService.hasComplaint(id, auth.getName());
        return Map.of("exists", exists);
    }

    @PostMapping("/{id}/complaint")
    public Map<String, Object> createComplaint(@PathVariable Integer id,
                                               @RequestBody ComplaintRequest request,
                                               Authentication auth) {
        requireUser(auth);
        libraryComplaintService.createComplaint(id, auth.getName(), request.text());
        return Map.of("ok", true);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Integer id, Authentication auth) {
        Users current = requireUser(auth);
        String role = roleOf(current);

        Path root = Path.of(uploadDir).toAbsolutePath().normalize();

        if (isAdmin(role)) {
            psyLibraryService.deletePostAsAdmin(id, root);
            return ResponseEntity.noContent().build();
        }

        if (!isPsychologist(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет прав на удаление");
        }

        psyLibraryService.deletePost(id, current.getId(), root);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/complaints/{id}/resolve")
    public Map<String, Object> resolveComplaint(@PathVariable Integer id, Authentication auth) {
        Users current = requireUser(auth);
        String role = roleOf(current);

        if (!isAdmin(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет прав администратора");
        }

        libraryComplaintService.resolve(id);
        return Map.of("ok", true);
    }

    private MobileLibraryPostResponse toPostDto(PsyLibrary post,
                                                Users current,
                                                String role,
                                                boolean isAdmin,
                                                boolean isStudent) {

        boolean owner = post.getUser() != null && post.getUser().getId().equals(current.getId());
        boolean canEdit = isAdmin || (isPsychologist(role) && owner);
        boolean canDelete = canEdit;
        boolean canComplain = isStudent;

        String type = post.getContentType() != null ? safe(post.getContentType().getName()) : "";
        String authorName = buildUserShortName(post.getUser());
        String authorEmail = post.getUser() != null ? post.getUser().getEmail() : null;

        String pdfUrl = null;
        if ("PDF".equalsIgnoreCase(type) && post.getFilePath() != null && !post.getFilePath().isBlank()) {
            pdfUrl = "/library/pdf/" + UriUtils.encodePathSegment(post.getFilePath(), StandardCharsets.UTF_8);
        }

        List<MobileLibraryComplaintResponse> complaints = List.of();
        if (isAdmin) {
            complaints = post.getComplaints().stream()
                    .map(this::toComplaintDto)
                    .toList();
        }

        return new MobileLibraryPostResponse(
                post.getId(),
                post.getTitle(),
                type,
                formatLocalDateTime(post.getCreatedAt()),
                authorName,
                authorEmail,
                post.getLibraryText(),
                post.getExternalUrl(),
                pdfUrl,
                post.getOriginalFilename(),
                canEdit,
                canDelete,
                canComplain,
                complaints
        );
    }

    private MobileLibraryComplaintResponse toComplaintDto(LibraryComplaint complaint) {
        boolean unresolved = complaint.getResolvedAt() == null;

        return new MobileLibraryComplaintResponse(
                complaint.getId(),
                unresolved ? "Новая" : "Решена",
                complaint.getComplaintText(),
                formatOffsetDateTime(complaint.getCreatedAt()),
                buildComplaintAuthorName(complaint.getAuthor()),
                complaint.getAuthor() != null ? complaint.getAuthor().getEmail() : null,
                unresolved
        );
    }

    private Users requireUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Нужно войти в систему");
        }

        return usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    private String roleOf(Users user) {
        return user.getRole_id() != null ? safe(user.getRole_id().getRoleName()) : "";
    }

    private boolean isAdmin(String role) {
        return "Администратор".equalsIgnoreCase(role) || "Админ".equalsIgnoreCase(role);
    }

    private boolean isStudent(String role) {
        return "Студент".equalsIgnoreCase(role);
    }

    private boolean isPsychologist(String role) {
        return "Психолог".equalsIgnoreCase(role);
    }

    private String formatLocalDateTime(LocalDateTime value) {
        return value == null ? null : value.format(LOCAL_FORMATTER);
    }

    private String formatOffsetDateTime(OffsetDateTime value) {
        return value == null ? null : value.format(OFFSET_FORMATTER);
    }

    private String buildUserShortName(Users user) {
        if (user == null) return null;

        String result = List.of(
                        safe(user.getName()),
                        safe(user.getSurname())
                ).stream()
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "));

        return result.isBlank() ? user.getEmail() : result;
    }

    private String buildComplaintAuthorName(Users user) {
        if (user == null) return null;

        String result = List.of(
                        safe(user.getName()),
                        safe(user.getSurname())
                ).stream()
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "));

        return result.isBlank() ? user.getEmail() : result;
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    public record ComplaintRequest(String text) {}

    public record MobileLibraryPageResponse(
            String role,
            boolean isAdmin,
            boolean isStudent,
            boolean canCreate,
            List<MobileLibraryPostResponse> posts
    ) {}

    public record MobileLibraryPostResponse(
            Integer id,
            String title,
            String contentType,
            String createdAt,
            String authorName,
            String authorEmail,
            String text,
            String url,
            String pdfUrl,
            String originalFilename,
            boolean canEdit,
            boolean canDelete,
            boolean canComplain,
            List<MobileLibraryComplaintResponse> complaints
    ) {}

    public record MobileLibraryComplaintResponse(
            Integer id,
            String status,
            String complaintText,
            String createdAt,
            String authorName,
            String authorEmail,
            boolean canResolve
    ) {}
}