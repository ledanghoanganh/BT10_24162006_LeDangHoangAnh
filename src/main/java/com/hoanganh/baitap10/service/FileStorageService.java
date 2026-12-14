package com.hoanganh.baitap10.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:D:/upload}") String uploadDir) throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadRoot);
    }

    public String storeFile(MultipartFile file, String prefix, String defaultExt) throws IOException {
        String originalName = file.getOriginalFilename();
        String ext = defaultExt;
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }
        String fileName = prefix + System.currentTimeMillis() + ext;
        Path targetLocation = this.uploadRoot.resolve(fileName).normalize();
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    public Resource loadAsResource(String fileName) throws IOException {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        Path filePath = this.uploadRoot.resolve(fileName).normalize();
        if (!filePath.startsWith(this.uploadRoot) || !Files.exists(filePath)) {
            return null;
        }
        Resource resource = new UrlResource(filePath.toUri());
        return (resource.exists() && resource.isReadable()) ? resource : null;
    }

    public void deleteLocalFile(String fileName) {
        if (fileName == null || fileName.isBlank() || fileName.startsWith("http")) {
            return;
        }
        try {
            Path filePath = this.uploadRoot.resolve(fileName).normalize();
            if (filePath.startsWith(this.uploadRoot)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
        }
    }
}
