package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.MobileVideoStartDto;
import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.VideoAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/video")
public class MobileVideoController {

    private final VideoAccessService videoAccessService;
    private final UsersRepository usersRepository;

    @GetMapping("/start/{registrationId}")
    public MobileVideoStartDto start(@PathVariable Integer registrationId,
                                     Authentication auth) {
        Registration reg = videoAccessService.getAllowedRegistration(registrationId, auth.getName());
        Users currentUser = usersRepository.findByEmail(auth.getName()).orElseThrow();

        return new MobileVideoStartDto(
                reg.getId(),
                "video-" + reg.getId(),
                currentUser.getId(),
                currentUser.getName()
        );
    }
}