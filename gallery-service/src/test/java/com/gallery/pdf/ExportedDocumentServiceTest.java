package com.gallery.pdf;

import com.gallery.exception.ConflictException;
import com.gallery.model.ExportedDocument;
import com.gallery.repository.ExportedDocumentRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExportedDocumentServiceTest {
    private final ExportedDocumentRepository repository = mock(ExportedDocumentRepository.class);
    private final PdfDocumentService documents = mock(PdfDocumentService.class);
    private final ExportedDocumentService service = new ExportedDocumentService(repository, documents);

    @Test
    void firstCallGeneratesAndStores() {
        when(repository.findByOwnerAndKey("alice", "k1")).thenReturn(Optional.empty());
        when(documents.albumCertificate(1L, "alice")).thenReturn(new byte[]{1, 2});

        ExportedDocumentService.Result result = service.albumCertificate(1L, "alice", "k1");

        assertFalse(result.replay());
        verify(repository).save(any(ExportedDocument.class));
    }

    @Test
    void repeatReturnsStoredDocumentWithoutGenerating() {
        ExportedDocument stored = new ExportedDocument();
        stored.setAlbumId(1L);
        stored.setContent(new byte[]{9, 9});
        when(repository.findByOwnerAndKey("alice", "k1")).thenReturn(Optional.of(stored));

        ExportedDocumentService.Result result = service.albumCertificate(1L, "alice", "k1");

        assertTrue(result.replay());
        assertArrayEquals(new byte[]{9, 9}, result.content());
        verify(documents, never()).albumCertificate(any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void sameKeyForAnotherAlbumIsConflict() {
        ExportedDocument stored = new ExportedDocument();
        stored.setAlbumId(1L);
        when(repository.findByOwnerAndKey("alice", "k1")).thenReturn(Optional.of(stored));

        assertThrows(ConflictException.class, () -> service.albumCertificate(2L, "alice", "k1"));
    }
}
