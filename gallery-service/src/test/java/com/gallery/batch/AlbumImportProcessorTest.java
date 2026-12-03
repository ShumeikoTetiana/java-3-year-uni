package com.gallery.batch;

import com.gallery.model.Album;
import com.gallery.repository.AlbumRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AlbumImportProcessorTest {
    private final AlbumRepository repository = mock(AlbumRepository.class);
    private final AlbumImportProcessor processor = new AlbumImportProcessor(repository);

    private AlbumRow row(String name, String description, String owner) {
        AlbumRow row = new AlbumRow();
        row.setName(name);
        row.setDescription(description);
        row.setOwner(owner);
        return row;
    }

    private Album album(String description) {
        Album album = new Album();
        album.setName("Travel");
        album.setOwner("alice");
        album.setDescription(description);
        return album;
    }

    @Test
    void newAlbumIsCreated() {
        when(repository.findFirstByOwnerAndNameOrderByIdAsc("alice", "Travel")).thenReturn(Optional.empty());

        Album result = processor.process(row("Travel", "Trip", "alice"));

        assertNotNull(result);
        assertEquals("Trip", result.getDescription());
    }

    @Test
    void changedAlbumIsUpdated() {
        Album existing = album("old");
        when(repository.findFirstByOwnerAndNameOrderByIdAsc("alice", "Travel")).thenReturn(Optional.of(existing));

        Album result = processor.process(row("Travel", "new", "alice"));

        assertEquals(existing, result);
        assertEquals("new", result.getDescription());
    }

    @Test
    void unchangedAlbumIsFiltered() {
        when(repository.findFirstByOwnerAndNameOrderByIdAsc("alice", "Travel")).thenReturn(Optional.of(album("same")));

        assertNull(processor.process(row("Travel", "same", "alice")));
    }

    @Test
    void invalidRowIsRejected() {
        assertThrows(InvalidRowException.class, () -> processor.process(row(" ", "d", "alice")));
        assertThrows(InvalidRowException.class, () -> processor.process(row("Travel", "d", null)));
        assertThrows(InvalidRowException.class, () -> processor.process(row("Travel", "x".repeat(1001), "alice")));
    }

    @Test
    void lineNumberCountsHeader() {
        AlbumRow row = new AlbumRow();
        row.setItemCount(3);

        assertEquals(4, row.getLineNumber());
    }
}
