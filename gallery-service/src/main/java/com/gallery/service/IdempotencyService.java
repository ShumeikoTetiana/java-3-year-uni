package com.gallery.service;

import com.gallery.model.IdempotencyRecord;
import com.gallery.repository.IdempotencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotencyService {
    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public <T> T execute(String owner, String key, Class<T> type, Supplier<T> action) {
        Optional<IdempotencyRecord> stored = repository.findByOwnerAndKey(owner, key);
        if (stored.isPresent()) {
            log.info("Idempotency-Key {} of {} replayed", key, owner);
            return objectMapper.readValue(stored.get().getResponse(), type);
        }
        T result = action.get();
        IdempotencyRecord record = new IdempotencyRecord();
        record.setOwner(owner);
        record.setKey(key);
        record.setResponse(objectMapper.writeValueAsString(result));
        repository.save(record);
        return result;
    }
}
