package com.gallery.pdf;

import com.gallery.exception.ConflictException;
import com.gallery.model.ExportedDocument;
import com.gallery.repository.ExportedDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExportedDocumentService {
    private final ExportedDocumentRepository repository;
    private final PdfDocumentService documents;

    public record Result(byte[] content, boolean replay) {}

    @Transactional
    public Result albumCertificate(Long albumId, String owner, String key) {
        Optional<ExportedDocument> stored = repository.findByOwnerAndKey(owner, key);
        if (stored.isPresent()) {
            if (!stored.get().getAlbumId().equals(albumId)) {
                throw new ConflictException("Idempotency-Key was already used for another album");
            }
            return new Result(stored.get().getContent(), true);
        }
        byte[] content = documents.albumCertificate(albumId, owner);
        ExportedDocument document = new ExportedDocument();
        document.setOwner(owner);
        document.setKey(key);
        document.setAlbumId(albumId);
        document.setContent(content);
        repository.save(document);
        return new Result(content, false);
    }
}
