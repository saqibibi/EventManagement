package com.saqib.eventmanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private final Path eventBannerDirectory = Path.of("uploads", "event-banners").toAbsolutePath().normalize();

    public String storeEventBanner(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new RuntimeException("Event banner must be a JPG, PNG, or WEBP image");
        }

        try {
            Files.createDirectories(eventBannerDirectory);
            String extension = getExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + extension;
            Path destination = eventBannerDirectory.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/event-banners/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not save event banner", e);
        }
    }

    private String getExtension(String originalFilename) {
        if (originalFilename == null) {
            return ".jpg";
        }

        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            return ".jpg";
        }

        String extension = originalFilename.substring(dotIndex).toLowerCase();
        return switch (extension) {
            case ".jpg", ".jpeg", ".png", ".webp" -> extension;
            default -> ".jpg";
        };
    }
}
