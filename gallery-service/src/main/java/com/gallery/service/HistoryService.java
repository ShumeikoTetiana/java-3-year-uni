package com.gallery.service;

import com.gallery.dto.HistoryEntry;
import com.gallery.exception.NotFoundException;
import com.gallery.model.Album;
import com.gallery.model.AuditRevision;
import com.gallery.model.Auditable;
import com.gallery.model.Photo;
import com.gallery.model.Tag;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HistoryService {
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<HistoryEntry> history(String entity, Long id) {
        Class<?> type = switch (entity) {
            case "albums" -> Album.class;
            case "photos" -> Photo.class;
            case "tags" -> Tag.class;
            default -> throw new NotFoundException("Unknown entity: " + entity);
        };
        List<?> rows = AuditReaderFactory.get(entityManager).createQuery()
                .forRevisionsOfEntity(type, false, true)
                .add(AuditEntity.id().eq(id))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();
        List<HistoryEntry> result = new ArrayList<>();
        for (Object row : rows) {
            Object[] parts = (Object[]) row;
            AuditRevision revision = (AuditRevision) parts[1];
            RevisionType operation = (RevisionType) parts[2];
            result.add(new HistoryEntry(revision.getId(), Instant.ofEpochMilli(revision.getTimestamp()),
                    revision.getUsername(), operation.name(), snapshot(parts[0])));
        }
        return result;
    }

    private Map<String, Object> snapshot(Object entity) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (entity instanceof Album a) {
            data.put("name", a.getName());
            data.put("description", a.getDescription());
            data.put("owner", a.getOwner());
        } else if (entity instanceof Photo p) {
            data.put("title", p.getTitle());
            data.put("url", p.getUrl());
            data.put("description", p.getDescription());
            data.put("accessLevel", p.getAccessLevel());
            data.put("owner", p.getOwner());
        } else if (entity instanceof Tag t) {
            data.put("name", t.getName());
        }
        if (entity instanceof Auditable a) {
            data.put("createdBy", a.getCreatedBy());
            data.put("updatedBy", a.getUpdatedBy());
        }
        return data;
    }
}
