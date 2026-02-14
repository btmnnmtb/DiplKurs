//package com.example.Dipl.Controller;
//
//import com.example.Dipl.DTOModel.CreateLinkPostDto;
//import com.example.Dipl.DTOModel.CreateTextPostDto;
//import com.example.Dipl.model.PsyLibrary;
//import com.example.Dipl.service.PsyLibraryService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.UrlResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.net.MalformedURLException;
//import java.nio.file.Path;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/library")
//public class PsyLibraryController {
//
//    private final PsyLibraryService libraryService;
//
//    @Value("${app.upload.dir}")
//    private String uploadDir;
//
//    @PostMapping("/text")
//    public PsyLibrary createText(@RequestParam Integer userId,
//                                 @RequestBody CreateTextPostDto dto) {
//        return libraryService.createTextPost(userId, dto);
//    }
//
//    @PostMapping("/link")
//    public PsyLibrary createLink(@RequestParam Integer userId,
//                                 @RequestBody CreateLinkPostDto dto) {
//        return libraryService.createLinkPost(userId, dto);
//    }
//
//    @PostMapping(value = "/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public PsyLibrary createPdf(@RequestParam Integer userId,
//                                @RequestParam String title,
//                                @RequestPart MultipartFile file) {
//
//        Path root = Path.of(uploadDir);
//        return libraryService.createPdfPost(userId, title, file, root);
//    }
//    @GetMapping("/pdf/{storedName}")
//    public ResponseEntity<Resource> download(@PathVariable String storedName) throws MalformedURLException {
//        Path root = Path.of(uploadDir);
//        Path file = root.resolve(storedName).normalize();
//
//        Resource resource = new UrlResource(file.toUri());
//        if (!resource.exists()) {
//            return ResponseEntity.notFound().build();
//        }
//
//        return ResponseEntity.ok()
//                .contentType(MediaType.APPLICATION_PDF)
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + storedName + "\"")
//                .body(resource);
//    }
//
//
//}
