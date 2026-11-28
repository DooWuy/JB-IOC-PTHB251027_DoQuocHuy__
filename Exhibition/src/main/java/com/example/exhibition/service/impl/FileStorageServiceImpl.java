package com.example.exhibition.service.impl;

import com.example.exhibition.exception.FileStorageException;
import com.example.exhibition.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final String PUBLIC_PATH = "/uploads/banners/";
    private static final Map<String, Set<String>> ALLOWED_TYPES = Map.of(
            "image/jpeg", Set.of("jpg", "jpeg"),
            "image/png", Set.of("png"),
            "image/webp", Set.of("webp")
    );

    private final Path uploadDirectory;

    public FileStorageServiceImpl(@Value("${app.file.upload-dir:uploads/banners}") String uploadDir) {
        this.uploadDirectory = Path.of(uploadDir).toAbsolutePath().normalize();
        createUploadDirectory();
    }

    @Override
    public String store(MultipartFile file) {
        validate(file);

        String extension = getExtension(file.getOriginalFilename());
        String storedFilename = UUID.randomUUID() + "." + extension;
        Path target = uploadDirectory.resolve(storedFilename).normalize();


        if (!target.startsWith(uploadDirectory)) {
            throw new FileStorageException("Đường dẫn lưu banner không hợp lệ");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target);
            return PUBLIC_PATH + storedFilename;
        } catch (IOException exception) {
            throw new FileStorageException("Không thể lưu tệp banner", exception);
        }
    }

    @Override
    public void delete(String storedPath) {
        if (storedPath == null || !storedPath.startsWith(PUBLIC_PATH)) {
            return;
        }

        String filename = storedPath.substring(PUBLIC_PATH.length());
        if (filename.isBlank() || filename.contains("/") || filename.contains("\\")) {
            return;
        }

        Path target = uploadDirectory.resolve(filename).normalize();
        if (!target.startsWith(uploadDirectory)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            throw new FileStorageException("Không thể xóa tệp banner", exception);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Tệp banner không được để trống");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new MaxUploadSizeExceededException(MAX_FILE_SIZE);
        }

        String contentType = file.getContentType();
        Set<String> allowedExtensions = ALLOWED_TYPES.get(contentType);
        String extension = getExtension(file.getOriginalFilename());
        if (allowedExtensions == null || !allowedExtensions.contains(extension)) {
            throw new FileStorageException("Banner chỉ chấp nhận định dạng JPG, JPEG, PNG hoặc WEBP");
        }
    }

    private String getExtension(String originalFilename) {
        if (originalFilename == null) {
            throw new FileStorageException("Tên tệp banner không hợp lệ");
        }

        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            throw new FileStorageException("Tệp banner phải có phần mở rộng hợp lệ");
        }
        return originalFilename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private void createUploadDirectory() {
        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException exception) {
            throw new FileStorageException("Không thể tạo thư mục lưu banner", exception);
        }
    }
}
