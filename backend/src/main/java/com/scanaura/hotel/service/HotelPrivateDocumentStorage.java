package com.scanaura.hotel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Component
public class HotelPrivateDocumentStorage {
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "application/pdf");
    @Value("${scanaura.hotel.private-document-dir:./private/hotel-documents}") private String directory;
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Document file is empty.");
        if (file.getSize() > 10L * 1024 * 1024) throw new IllegalArgumentException("Document must be 10 MB or smaller.");
        if (!ALLOWED.contains(file.getContentType())) throw new IllegalArgumentException("Only JPG, PNG or PDF documents are accepted.");
        String key = UUID.randomUUID().toString();
        try { Path root = Paths.get(directory).toAbsolutePath().normalize(); Files.createDirectories(root);
            Path target = root.resolve(key).normalize(); if (!target.startsWith(root)) throw new IllegalArgumentException("Invalid document path.");
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING); return key;
        } catch (IOException ex) { throw new IllegalStateException("Unable to store guest document securely.", ex); }
    }
    public Path resolve(String key) {
        Path root = Paths.get(directory).toAbsolutePath().normalize(); Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) throw new IllegalArgumentException("Invalid document key."); return path;
    }
    public void delete(String key) { try { Files.deleteIfExists(resolve(key)); } catch (IOException ignored) {} }
}
