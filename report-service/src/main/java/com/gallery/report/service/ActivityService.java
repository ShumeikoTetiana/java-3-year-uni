package com.gallery.report.service;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.report.model.ActivityEvent;
import com.gallery.report.repository.ActivityEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityEventRepository repository;

    @Transactional
    public boolean record(GalleryEvent event) {
        if (repository.existsById(event.eventId())) {
            log.info("Event {} already processed - skipped", event.eventId());
            return false;
        }
        ActivityEvent entity = new ActivityEvent();
        entity.setEventId(event.eventId());
        entity.setEventType(event.type());
        entity.setOwner(event.owner());
        entity.setSubject(event.subject());
        entity.setOccurredAt(event.occurredAt());
        repository.save(entity);
        log.info("Event {} ({}) stored", event.type(), event.eventId());
        return true;
    }
}
