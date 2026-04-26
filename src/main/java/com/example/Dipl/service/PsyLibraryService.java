package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.CreateLinkPostDto;
import com.example.Dipl.DTOModel.CreateTextPostDto;
import com.example.Dipl.model.ContentType;
import com.example.Dipl.model.LibraryComplaint;
import com.example.Dipl.model.PsyLibrary;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.ContentTypeRepository;
import com.example.Dipl.repository.LibraryComplaintRepository;
import com.example.Dipl.repository.PsyLibraryRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PsyLibraryService {

    private final PsyLibraryRepository libraryRepo;
    private final ContentTypeRepository contentTypeRepo;
    private final UsersRepository usersRepo;
    private final LibraryComplaintRepository libraryComplaintRepo;
    @Audit(action = AuditAction.CREATE)
    public PsyLibrary createTextPost(String email, CreateTextPostDto dto) {
        Users user = usersRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        ContentType type = contentTypeRepo.findByNameIgnoreCase("Текст")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип 'Текст' не найден"));

        PsyLibrary post = new PsyLibrary();
        post.setUser(user);
        post.setContentType(type);
        post.setTitle(dto.title());
        post.setLibraryText(dto.text());

        // на всякий случай очищаем остальные поля
        post.setExternalUrl(null);
        post.setFilePath(null);
        post.setOriginalFilename(null);

        return libraryRepo.save(post);
    }
    @Audit(action = AuditAction.CREATE)
    public PsyLibrary createLinkPost(Integer userId, CreateLinkPostDto dto) {
        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        ContentType type = contentTypeRepo.findByNameIgnoreCase("Ссылка")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип 'Ссылка' не найден"));

        PsyLibrary post = new PsyLibrary();
        post.setUser(user);
        post.setContentType(type);
        post.setTitle(dto.title());
        post.setExternalUrl(dto.url());

        post.setLibraryText(null);
        post.setFilePath(null);
        post.setOriginalFilename(null);

        return libraryRepo.save(post);
    }
    @Audit(action = AuditAction.CREATE)
    public PsyLibrary createPdfPost(Integer userId, String title, MultipartFile file, Path uploadRoot) {
        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        ContentType type = contentTypeRepo.findByNameIgnoreCase("PDF")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип 'PDF' не найден"));

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл пустой");
        }

        try {
            Files.createDirectories(uploadRoot);

            String safeOriginal = file.getOriginalFilename() == null ? "file.pdf" : file.getOriginalFilename();
            String ext = safeOriginal.contains(".") ? safeOriginal.substring(safeOriginal.lastIndexOf('.')) : ".pdf";
            String storedName = java.util.UUID.randomUUID() + ext;

            Path storedPath = uploadRoot.resolve(storedName);
            file.transferTo(storedPath.toFile());

            PsyLibrary post = new PsyLibrary();
            post.setUser(user);
            post.setContentType(type);
            post.setTitle(title);

            post.setFilePath(storedName);              // что хранить в БД: имя файла
            post.setOriginalFilename(safeOriginal);    // оригинальное имя

            post.setLibraryText(null);
            post.setExternalUrl(null);

            return libraryRepo.save(post);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка сохранения файла", e);
        }

    }
    @Audit(action = AuditAction.DELETE)
    public void deletePost(Integer postId, Integer userId, Path uploadRoot) {

        PsyLibrary post = libraryRepo.findByIdAndUser_Id(postId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        // если PDF — удалим файл
        if (post.getFilePath() != null && !post.getFilePath().isBlank()) {
            try {
                Path storedPath = uploadRoot.resolve(post.getFilePath()).normalize();
                Files.deleteIfExists(storedPath);
            } catch (Exception e) {
                // можно логировать, а можно падать — решай сам
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось удалить файл", e);
            }
        }

        libraryRepo.delete(post);
    }
    @Audit(action = AuditAction.UPDATE)
    public PsyLibrary updateTextPost(Integer postId, Integer userId, String title, String text) {
        PsyLibrary post = libraryRepo.findByIdAndUser_Id(postId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        if (!post.getContentType().getName().equalsIgnoreCase("Текст")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это не текстовая публикация");
        }

        post.setTitle(title);
        post.setLibraryText(text);
        return libraryRepo.save(post);
    }
    @Audit(action = AuditAction.UPDATE)
    public PsyLibrary updateLinkPost(Integer postId, Integer userId, String title, String url) {
        PsyLibrary post = libraryRepo.findByIdAndUser_Id(postId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        if (!post.getContentType().getName().equalsIgnoreCase("Ссылка")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это не публикация-ссылка");
        }

        post.setTitle(title);
        post.setExternalUrl(url);
        return libraryRepo.save(post);
    }

    public PsyLibrary updateTitle(Integer postId, Integer userId, String title) {
        PsyLibrary post = libraryRepo.findByIdAndUser_Id(postId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        post.setTitle(title);
        return libraryRepo.save(post);
    }
    @Audit(action = AuditAction.UPDATE)
    public PsyLibrary updatePdfPost(Integer postId,
                                    Integer userId,
                                    String title,
                                    MultipartFile newFile,
                                    Path uploadRoot) {

        PsyLibrary post = libraryRepo.findByIdAndUser_Id(postId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        if (!post.getContentType().getName().equalsIgnoreCase("PDF")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это не PDF-публикация");
        }

        post.setTitle(title);

        if (newFile == null || newFile.isEmpty()) {
            return libraryRepo.save(post);
        }

        try {
            Files.createDirectories(uploadRoot);

            String safeOriginal = newFile.getOriginalFilename() == null ? "file.pdf" : newFile.getOriginalFilename();
            String ext = safeOriginal.contains(".") ? safeOriginal.substring(safeOriginal.lastIndexOf('.')) : ".pdf";
            String storedName = java.util.UUID.randomUUID() + ext;

            Path storedPath = uploadRoot.resolve(storedName).normalize();
            newFile.transferTo(storedPath.toFile());

            if (post.getFilePath() != null && !post.getFilePath().isBlank()) {
                Files.deleteIfExists(uploadRoot.resolve(post.getFilePath()).normalize());
            }

            post.setFilePath(storedName);
            post.setOriginalFilename(safeOriginal);

            return libraryRepo.save(post);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка сохранения файла", e);
        }
    }

    @Transactional
    public void resolve(Integer idComplaint) {
        LibraryComplaint c = libraryComplaintRepo.findById(idComplaint)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Жалоба не найдена"));

        if (c.getResolvedAt() != null) return;

        c.setResolvedAt(OffsetDateTime.now());
        libraryComplaintRepo.save(c);
    }
    @Audit(action = AuditAction.DELETE)
    public void deletePostAsAdmin(Integer postId, Path uploadRoot) {
        PsyLibrary post = libraryRepo.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Публикация не найдена"));

        if (post.getFilePath() != null && !post.getFilePath().isBlank()) {
            try {
                Files.deleteIfExists(uploadRoot.resolve(post.getFilePath()).normalize());
            } catch (Exception e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось удалить файл", e);
            }
        }

        libraryRepo.delete(post);
    }

}




