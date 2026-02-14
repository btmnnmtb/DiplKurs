package com.example.Dipl.service;

import com.example.Dipl.model.UserFile;
import com.example.Dipl.repository.FilesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final FilesRepository filesRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public UserFile save(MultipartFile file) {
        try {
            java.nio.file.Files.createDirectories(Paths.get(uploadDir));


            String extension = getExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + extension;

            Path target = Paths.get(uploadDir).resolve(filename);
            java.nio.file.Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            UserFile entity = UserFile.builder()
                    .storagePath(target.toString())
                    .mimeType(file.getContentType())
                    .createdAt(LocalDateTime.now())
                    .build();

            return filesRepository.save(entity);

        } catch (IOException e) {
            throw new RuntimeException("File saving error", e);
        }
    }

    public Resource loadAsResource(Integer fileId) {
        UserFile file = filesRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

        try {
            Path path = Paths.get(file.getStoragePath());
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not readable");
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new RuntimeException("File load error", e);
        }
    }

    public String getContentType(Integer fileId) {
        return filesRepository.findById(fileId)
                .map(UserFile::getMimeType)
                .orElse("application/octet-stream");
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? "" : filename.substring(dot);
    }
    public UserFile saveBufferedImage(BufferedImage img, String format) {
        try {
            Files.createDirectories(Paths.get(uploadDir));

            String extension = "." + format.toLowerCase();
            String filename = UUID.randomUUID() + extension;

            Path target = Paths.get(uploadDir).resolve(filename);

            boolean ok = ImageIO.write(img, format, target.toFile());
            if (!ok) {
                throw new RuntimeException("No ImageIO writer for format: " + format);
            }

            UserFile entity = UserFile.builder()
                    .storagePath(target.toString())
                    .mimeType("image/" + format.toLowerCase())
                    .createdAt(LocalDateTime.now())
                    .build();

            return filesRepository.save(entity);

        } catch (IOException e) {
            throw new RuntimeException("File saving error", e);
        }
    }

}
