package com.gallery.repository;

import com.gallery.model.ExportedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExportedDocumentRepository extends JpaRepository<ExportedDocument, Long> {
    Optional<ExportedDocument> findByOwnerAndKey(String owner, String key);
}
