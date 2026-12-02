package ecommerce_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES =
        Set.of("image/jpeg", "image/png", "image/webp");

    private final Path uploadPath;

    public FileStorageService(
            @Value("${app.upload.dir}") String uploadDir)
            throws IOException {

        this.uploadPath = Paths.get(uploadDir)
            .toAbsolutePath()
            .normalize();

        Files.createDirectories(uploadPath);
    }

    public String upload(MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                "Please select an image"
            );
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                "Maximum image size is 5MB"
            );
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                "Only JPG, PNG and WEBP images are allowed"
            );
        }

        String originalName = file.getOriginalFilename();

        String extension = originalName == null
            ? ""
            : originalName.substring(
                originalName.lastIndexOf(".") + 1
            ).toLowerCase();

        if (!Set.of("jpg", "jpeg", "png", "webp")
                .contains(extension)) {
            throw new IllegalArgumentException(
                "Invalid image extension"
            );
        }

        String fileName =
            UUID.randomUUID() + "." + extension;

        Path destination =
            uploadPath.resolve(fileName).normalize();

        if (!destination.startsWith(uploadPath)) {
            throw new IllegalArgumentException(
                "Invalid file path"
            );
        }

        Files.copy(
            file.getInputStream(),
            destination,
            StandardCopyOption.REPLACE_EXISTING
        );

        return "/uploads/products/" + fileName;
    }
}
