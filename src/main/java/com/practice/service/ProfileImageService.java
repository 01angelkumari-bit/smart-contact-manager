package com.practice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.NoSuchFileException;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfileImageService {

    @Value("${app.profile-upload.dir:uploads/profiles}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    // SAVE PROFILE IMAGE
    public String saveImage(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB."
            );
        }

        String contentType = file.getContentType();

        Set<String> allowedTypes = Set.of(
                "image/jpeg",
                "image/png",
                "image/webp"
        );

        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Only JPG, PNG and WEBP images are allowed."
            );
        }

        String extension;

        switch (contentType) {
            case "image/jpeg":
                extension = ".jpg";
                break;

            case "image/png":
                extension = ".png";
                break;

            case "image/webp":
                extension = ".webp";
                break;

            default:
                throw new IllegalArgumentException("Invalid image format.");
        }

        Path uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID() + extension;

        Path destination = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), destination);

        return "/profile-images/" + fileName;
    }


    // DELETE OLD PROFILE IMAGE
    public void deleteImage(String imageUrl) throws IOException {

        if (imageUrl == null ||
                !imageUrl.startsWith("/profile-images/")) {
            return;
        }

        String fileName = imageUrl.substring(
                "/profile-images/".length()
        );

        if (!fileName.matches("[a-fA-F0-9-]+\\.(jpg|png|webp)")) {
            return;
        }

        Path uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.deleteIfExists(uploadPath.resolve(fileName));
    }


    // LOAD PROFILE IMAGE
    public Resource loadImage(String imageUrl) throws IOException {

        if (imageUrl == null ||
                !imageUrl.startsWith("/profile-images/")) {
            throw new NoSuchFileException("Image not found.");
        }

        String fileName = imageUrl.substring(
                "/profile-images/".length()
        );

        if (!fileName.matches("[a-fA-F0-9-]+\\.(jpg|png|webp)")) {
            throw new NoSuchFileException("Invalid image filename.");
        }

        Path uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path imagePath = uploadPath.resolve(fileName).normalize();

        if (!imagePath.startsWith(uploadPath) ||
                !Files.isRegularFile(imagePath)) {
            throw new NoSuchFileException("Image not found.");
        }

        return new UrlResource(imagePath.toUri());
    }
}