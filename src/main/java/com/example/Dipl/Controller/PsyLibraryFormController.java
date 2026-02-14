package com.example.Dipl.Controller;

import com.example.Dipl.DTOModel.CreateLinkPostDto;
import com.example.Dipl.DTOModel.CreateTextPostDto;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.PsyLibraryService;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.MalformedURLException;
import java.nio.file.Path;

@Controller
@RequiredArgsConstructor
@RequestMapping("/library")
public class PsyLibraryFormController {

    private final PsyLibraryService libraryService;
    private final UsersRepository usersRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    // ===== ТЕКСТ (форма отправляет обычные поля) =====
    @PostMapping("/text")
    public String createText(Authentication auth,
                             @RequestParam String title,
                             @RequestParam("text") String text) {

        String email = auth.getName();
        libraryService.createTextPost(email, new CreateTextPostDto(title, text));
        return "redirect:/library";
    }

    @PostMapping("/link")
    public String createLink(@RequestParam Integer userId,
                             @RequestParam String title,
                             @RequestParam("url") String url) {
        libraryService.createLinkPost(userId, new CreateLinkPostDto(title, url));
        return "redirect:/library";
    }


    // ===== PDF =====
    @PostMapping(value = "/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String createPdf(@RequestParam Integer userId,
                            @RequestParam String title,
                            @RequestParam("file") MultipartFile file) {

        Path root = Path.of(uploadDir).toAbsolutePath().normalize();
        libraryService.createPdfPost(userId, title, file, root);
        return "redirect:/library";
    }

    // ===== Отдача PDF =====
    @GetMapping("/pdf/{storedName}")
    public ResponseEntity<Resource> download(@PathVariable String storedName) throws MalformedURLException {
        Path root = Path.of(uploadDir);
        Path file = root.resolve(storedName).normalize();

        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + storedName + "\"")
                .body(resource);
    }





}
