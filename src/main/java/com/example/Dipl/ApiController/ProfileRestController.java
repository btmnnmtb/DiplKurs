package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.UserProfileDto;
import com.example.Dipl.model.UserFile;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.FilesRepository;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileRestController  {
    private final UsersRepository usersRepository;
    private final FileStorageService fileStorageService;

    @GetMapping("/me")
    public UserProfileDto me (Authentication authentication) {
        String email = authentication.getName();
        Users user = usersRepository.findByEmail(email).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String avatarUrl = (user.getAvatarFile()== null)?null : "/api/files/"+user.getAvatarFile().getId();
        return new UserProfileDto(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getMidlename(),
                user.getAge(),
                user.getPhone(),
                user.getEmail(),
                avatarUrl
        );
    }
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserProfileDto uploadAvatar(@RequestPart("file") MultipartFile file,
                                       Authentication auth) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty file");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max 5MB");
        }

        String ct = file.getContentType();
        if (ct == null || !(ct.equals("image/jpeg") || ct.equals("image/png") || ct.equals("image/webp"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPG/PNG/WEBP");
        }

        final BufferedImage image;
        try {
            image = ImageIO.read(file.getInputStream());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot read image");
        }

        if (image == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нет картинки");
        }

        if (image.getWidth() > 100 || image.getHeight() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Максимальный размер 100x100 пикселей");
        }

        Users u = usersRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        UserFile saved = fileStorageService.save(file);

        u.setAvatarFile(saved);
        usersRepository.save(u);

        String avatarUrl = "/api/files/" + saved.getId();
        return new UserProfileDto(u.getId(), u.getName(), u.getSurname(), u.getMidlename(),
                u.getAge(), u.getPhone(), u.getEmail(), avatarUrl);
    }

    @PostMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserProfileDto patch(Authentication authentication, @Valid @RequestBody UserProfileDto dto) {
        Users users = usersRepository.findByEmail(authentication.getName()) .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (dto.name() != null) users.setName(dto.name().trim());
        if (dto.surname() != null) users.setSurname(dto.surname().trim());
        if (dto.midlename() != null) users.setMidlename(dto.midlename().trim());
        if (dto.age() != null) users.setAge(dto.age());
        if (dto.phone() != null) users.setPhone(dto.phone().trim());

        usersRepository.save(users);
        String avatarUrl = (users.getAvatarFile() == null) ? null : "/api/files/" + users.getAvatarFile().getId();
        return new UserProfileDto(users.getId(), users.getName(), users.getSurname(), users.getMidlename(),
                users.getAge(), users.getPhone(), users.getEmail() , avatarUrl);

    }

}
