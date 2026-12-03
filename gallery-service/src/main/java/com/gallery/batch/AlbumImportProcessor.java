package com.gallery.batch;

import com.gallery.model.Album;
import com.gallery.repository.AlbumRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AlbumImportProcessor implements ItemProcessor<AlbumRow, Album> {
    private final AlbumRepository albumRepository;

    @Override
    public Album process(AlbumRow row) {
        String name = trim(row.getName());
        String owner = trim(row.getOwner());
        String description = trim(row.getDescription());
        if (name == null || name.length() > 255) {
            throw new InvalidRowException("name is required (max 255 chars)");
        }
        if (owner == null || owner.length() > 255) {
            throw new InvalidRowException("owner is required (max 255 chars)");
        }
        if (description != null && description.length() > 1000) {
            throw new InvalidRowException("description is too long (max 1000 chars)");
        }
        Optional<Album> existing = albumRepository.findFirstByOwnerAndNameOrderByIdAsc(owner, name);
        if (existing.isEmpty()) {
            Album album = new Album();
            album.setName(name);
            album.setOwner(owner);
            album.setDescription(description);
            return album;
        }
        Album album = existing.get();
        if (Objects.equals(trim(album.getDescription()), description)) {
            return null;
        }
        album.setDescription(description);
        return album;
    }

    private static String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
