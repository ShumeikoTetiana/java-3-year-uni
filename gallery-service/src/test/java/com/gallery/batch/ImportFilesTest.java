package com.gallery.batch;

import com.gallery.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImportFilesTest {
    @TempDir
    Path dir;

    @Test
    void existingCsvIsResolved() throws IOException {
        Files.writeString(dir.resolve("a.csv"), "x");
        ImportFiles files = new ImportFiles(dir.toString());

        assertEquals(dir.resolve("a.csv").toAbsolutePath().normalize(), files.resolve("a.csv"));
    }

    @Test
    void pathTraversalIsRejected() {
        ImportFiles files = new ImportFiles(dir.toString());

        assertThrows(IllegalArgumentException.class, () -> files.resolve("../secret.csv"));
        assertThrows(IllegalArgumentException.class, () -> files.resolve("..\\secret.csv"));
        assertThrows(IllegalArgumentException.class, () -> files.resolve("/etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> files.resolve("a.txt"));
    }

    @Test
    void missingFileIsNotFound() {
        ImportFiles files = new ImportFiles(dir.toString());

        assertThrows(NotFoundException.class, () -> files.resolve("none.csv"));
    }

    @Test
    void sameContentGivesSameHash() throws IOException {
        Files.writeString(dir.resolve("a.csv"), "x");
        Files.writeString(dir.resolve("b.csv"), "x");
        ImportFiles files = new ImportFiles(dir.toString());

        assertEquals(files.sha256(dir.resolve("a.csv")), files.sha256(dir.resolve("b.csv")));
    }
}
