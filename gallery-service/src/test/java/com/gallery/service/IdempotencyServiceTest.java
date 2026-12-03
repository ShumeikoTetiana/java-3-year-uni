package com.gallery.service;

import com.gallery.dto.PhotoResponse;
import com.gallery.model.AccessLevel;
import com.gallery.model.IdempotencyRecord;
import com.gallery.repository.IdempotencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IdempotencyServiceTest {

    private final IdempotencyRepository repository = mock(IdempotencyRepository.class);
    private final ObjectMapper mapper = JsonMapper.builder().build();
    private IdempotencyService service;
    private final AtomicInteger calls = new AtomicInteger();

    @BeforeEach
    void setUp() {
        service = new IdempotencyService(repository, mapper);
    }

    private PhotoResponse create() {
        return new PhotoResponse((long) calls.incrementAndGet(), "t", "u", "d",
                AccessLevel.PUBLIC, null, Set.of(), null);
    }

    @Test
    void firstCallExecutesAndStores() {
        when(repository.findByOwnerAndKey("alice", "k1")).thenReturn(Optional.empty());

        PhotoResponse result = service.execute("alice", "k1", PhotoResponse.class, this::create);

        assertEquals(1L, result.id());
        verify(repository).save(any(IdempotencyRecord.class));
    }

    @Test
    void repeatReturnsStoredResponseWithoutExecuting() {
        IdempotencyRecord stored = new IdempotencyRecord();
        stored.setResponse(mapper.writeValueAsString(create()));
        when(repository.findByOwnerAndKey("alice", "k1")).thenReturn(Optional.of(stored));

        PhotoResponse result = service.execute("alice", "k1", PhotoResponse.class, this::create);

        assertEquals(1L, result.id());
        assertEquals(1, calls.get());
        verify(repository, never()).save(any());
    }

    @Test
    void sameKeyForAnotherUserIsNewRequest() {
        when(repository.findByOwnerAndKey("bob", "k1")).thenReturn(Optional.empty());

        service.execute("bob", "k1", PhotoResponse.class, this::create);

        verify(repository).findByOwnerAndKey("bob", "k1");
        verify(repository).save(any(IdempotencyRecord.class));
    }

    @Test
    void failedActionIsNotStored() {
        when(repository.findByOwnerAndKey("alice", "k2")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                service.execute("alice", "k2", PhotoResponse.class, () -> {
                    throw new IllegalStateException("boom");
                }));

        verify(repository, never()).save(any());
    }
}
