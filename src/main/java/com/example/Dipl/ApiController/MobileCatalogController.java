package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.FormDataDto;
import com.example.Dipl.DTOModel.MobileApiMessageDto;
import com.example.Dipl.DTOModel.MobileBookingRequestDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.BookingService;
import com.example.Dipl.service.FormDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile")
public class MobileCatalogController {

    private final UsersRepository usersRepository;
    private final FormDataService formDataService;
    private final BookingService bookingService;

    @GetMapping("/form-data")
    public ResponseEntity<FormDataDto> getFormData(Authentication authentication) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        FormDataDto formData = formDataService.getOrEmpty(me.getEmail());
        return ResponseEntity.ok(formData);
    }

    @PostMapping("/registrations/form")
    public ResponseEntity<MobileApiMessageDto> saveForm(
            @RequestBody @Valid FormDataDto dto,
            Authentication authentication
    ) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        formDataService.saveOrUpdateFormData(dto, me.getEmail());

        return ResponseEntity.ok(new MobileApiMessageDto(true, "Анкета успешно сохранена"));
    }

    @PostMapping("/registrations/book")
    public ResponseEntity<MobileApiMessageDto> book(
            @RequestBody @Valid MobileBookingRequestDto request,
            Authentication authentication
    ) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        try {
            bookingService.book(request.getSlotId(), me.getId(), request.getLocationId());
            return ResponseEntity.ok(new MobileApiMessageDto(true, "Вы успешно записались!"));
        } catch (ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode())
                    .body(new MobileApiMessageDto(false, ex.getReason()));
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest()
                    .body(new MobileApiMessageDto(false,
                            "Ошибка сохранения. Возможно, слот уже заняли."));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(new MobileApiMessageDto(false,
                            ex.getClass().getSimpleName() + ": " + ex.getMessage()));
        }
    }
}