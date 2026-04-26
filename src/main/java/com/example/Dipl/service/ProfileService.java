package com.example.Dipl.service;

import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.AdminUpdateUserDto;
import com.example.Dipl.DTOModel.ChangePasswordDto;
import com.example.Dipl.DTOModel.UpdateProfileDto;
import com.example.Dipl.model.*;
import com.example.Dipl.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UsersRepository usersRepository;
    private final FileStorageService fileStorageService;
    private final PsyProfileRepository  psyProfileRepository;
    private final PsyDocumentRepository  psyDocumentRepository;
    private final DocTypeRepository docTypeRepository;
    private final EducationRepository educationRepository;
    private final UsersStatusRepository usersStatusRepository;
    private final PasswordEncoder passwordEncoder;


    public Users getByEmail(String email) {
        return usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Audit(action = AuditAction.UPDATE)
    @Transactional
    public void updateProfile(String email, UpdateProfileDto form) {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        user.setName(form.name());
        user.setSurname(form.surname());
        user.setMidlename(form.midlename());
        user.setAge(form.age());
        user.setPhone(form.phone());

        String role = user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "";
        if ("Психолог".equals(role)) {
            PsyProfile pp = psyProfileRepository.findById(user.getId())
                    .orElseGet(() -> getOrCreatePsyProfile(user.getId()));

            pp.setWorkExperience(form.workExperience());

            if (form.educationId() == null) {
                pp.setEducation(null);
            } else {
                Education edu = educationRepository.findById(form.educationId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Образование не найдено"));
                pp.setEducation(edu);
            }

            psyProfileRepository.save(pp);
        }

        usersRepository.save(user);
    }
    @Audit(action = AuditAction.UPDATE)
    public void updateAvatar(String email, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите файл");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Максимум 5MB");
        }

        String ct = file.getContentType();
        if (ct == null || !(ct.equals("image/jpeg") || ct.equals("image/png") || ct.equals("image/webp"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только JPG/PNG/WEBP");
        }

        try {
            BufferedImage original = ImageIO.read(file.getInputStream());
            if (original == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это не изображение");
            }


            BufferedImage avatar = cropAndResize(original, 55);

            UserFile saved = fileStorageService.saveBufferedImage(avatar, "png");

            Users u = getByEmail(email);
            u.setAvatarFile(saved);
            usersRepository.save(u);

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ошибка обработки изображения");
        }
    }

    private BufferedImage cropAndResize(BufferedImage src, int size) {
        int width = src.getWidth();
        int height = src.getHeight();

        int square = Math.min(width, height);
        int x = (width - square) / 2;
        int y = (height - square) / 2;

        BufferedImage cropped = src.getSubimage(x, y, square, square);

        BufferedImage resized = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(cropped, 0, 0, size, size, null);
        } finally {
            g.dispose();
        }
        return resized;
    }

    public PsyProfile getOrCreatePsyProfile(Integer userId) {
        return psyProfileRepository.findById(userId)
                .orElseGet(() -> {
                    PsyProfile p = new PsyProfile();

                    p.setUser(usersRepository.getReferenceById(userId));

                    Education edu = educationRepository.findByName("Баклавриат")
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "В таблице education нет записи 'Баклавриат'"
                            ));

                    p.setEducation(edu);

                    return psyProfileRepository.save(p);
                });
    }

    public List<PsyDocument> getPsyDocuments(Integer userId) {
        return psyDocumentRepository.findByPsyUser_IdOrderByUploadedAtDesc(userId);
    }

    public List<DocType> getDocTypes() {
        return docTypeRepository.findAllByOrderByDocTypeNameAsc();
    }

    public void addPsyDocument(Integer userId, Integer docTypeId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл не выбран");
        }

        DocType type = docTypeRepository.findById(docTypeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неизвестный тип документа"));

        // Сохраняем файл (подставь правильный метод своего FileStorageService)
        UserFile savedFile = fileStorageService.save(file);

        PsyDocument doc = new PsyDocument();
        doc.setPsyUser(usersRepository.getReferenceById(userId)); // важно: psyUser
        doc.setDocType(type);
        doc.setFile(savedFile);

        psyDocumentRepository.save(doc);
    }


    public void deletePsyDocument(Integer userId, Integer docId) {
        PsyDocument doc = psyDocumentRepository.findById(docId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Документ не найден"));

        if (!userId.equals(doc.getPsyUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя удалить чужой документ");
        }

        psyDocumentRepository.delete(doc);
    }
    @Transactional
    public void adminUpdateUser(AdminUpdateUserDto form) {

        Users user = usersRepository.findById(form.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        user.setName(form.name());
        user.setSurname(form.surname());
        user.setMidlename(form.midlename());
        user.setAge(form.age());
        user.setPhone(form.phone());

        UsersStatus st = usersStatusRepository.findById(form.userStatusId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус не найден"));
        user.setStatus_id(st);

        String role = user.getRole_id() != null ? user.getRole_id().getRoleName().trim() : "";
        if ("Психолог".equals(role)) {
            PsyProfile pp = psyProfileRepository.findById(user.getId())
                    .orElseGet(() -> getOrCreatePsyProfile(user.getId()));

            pp.setWorkExperience(form.workExperience());

            if (form.educationId() == null) {
                pp.setEducation(null);
            } else {
                Education edu = educationRepository.findById(form.educationId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Образование не найдено"));
                pp.setEducation(edu);
            }

            psyProfileRepository.save(pp);
        }

        usersRepository.save(user);
    }
    @Transactional
    public void changePassword(String email, ChangePasswordDto dto) {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Текущий пароль введён неверно");
        }

        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Новый пароль и подтверждение не совпадают");
        }

        if (dto.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("Новый пароль должен содержать не менее 6 символов");
        }

        if (passwordEncoder.matches(dto.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Новый пароль не должен совпадать со старым");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        usersRepository.save(user);
    }



}




