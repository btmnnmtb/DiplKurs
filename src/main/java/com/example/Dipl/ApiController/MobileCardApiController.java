package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.PsychologistCardDto;
import com.example.Dipl.repository.PsyProfileRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile")
@RequiredArgsConstructor
public class MobileCardApiController {

    private final PsyProfileRepository psyProfileRepository;

    @GetMapping("/psychologists")
    public ResponseEntity<List<PsychologistCardDto>> getPsychologists() {
        List<PsychologistCardDto> cards = psyProfileRepository.findCatalogCards();
        return ResponseEntity.ok(cards);
    }
}

