package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.UpdateProfileDto;
import com.example.Dipl.DTOModel.UserProfileDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/profile")
public class MobileProfileController {

    private final UsersRepository usersRepository;
    private final ProfileService profileService;

    @GetMapping("/me")
    public UserProfileDto me(Authentication authentication) {
        String email = authentication.getName();

        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String avatarUrl = (user.getAvatarFile() == null)
                ? null
                : "/api/files/" + user.getAvatarFile().getId();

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
                                       Authentication authentication) {
        profileService.updateAvatar(authentication.getName(), file);
        return me(authentication);
    }

    @PostMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserProfileDto updateMe(Authentication authentication,
                                   @Valid @RequestBody UserProfileDto dto) {
        profileService.updateProfile(
                authentication.getName(),
                new UpdateProfileDto(
                        dto.name(),
                        dto.surname(),
                        dto.midlename(),
                        dto.age(),
                        dto.phone(),
                        null,
                        null
                )
        );

        return me(authentication);
    }
}