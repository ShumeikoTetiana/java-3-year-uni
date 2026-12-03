package com.gallery.batch;

import com.gallery.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class ImportFiles {
    private final Path baseDir;

    public ImportFiles(@Value("${gallery.import.dir}") String dir) {
        this.baseDir = Path.of(dir).toAbsolutePath().normalize();
    }

    public Path resolve(String fileName) {
        if (fileName == null || !fileName.matches("[A-Za-z0-9._-]+\\.csv")) {
            throw new IllegalArgumentException("Invalid file name: only [A-Za-z0-9._-] and .csv extension are allowed");
        }
        Path file = baseDir.resolve(fileName).normalize();
        if (!file.startsWith(baseDir)) {
            throw new IllegalArgumentException("Invalid file name");
        }
        if (!Files.isRegularFile(file)) {
            throw new NotFoundException("Import file not found: " + fileName);
        }
        return file;
    }

    public String sha256(Path file) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file));
            return HexFormat.of().formatHex(hash);
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Cannot read import file", e);
        }
    }
}
