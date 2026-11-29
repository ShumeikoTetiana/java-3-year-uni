package com.gallery.report.service;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.report.model.ActivityEvent;
import com.gallery.report.repository.ActivityEventRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActivityServiceTest {

    private final List<ActivityEvent> stored = new ArrayList<>();

    private ActivityService service() {
        ActivityEventRepository repository = mock(ActivityEventRepository.class);
        when(repository.existsById(any(UUID.class)))
                .thenAnswer(i -> stored.stream().anyMatch(e -> e.getEventId().equals(i.getArgument(0))));
        when(repository.save(any(ActivityEvent.class))).thenAnswer(i -> {
            stored.add(i.getArgument(0));
            return i.getArgument(0);
        });
        return new ActivityService(repository);
    }

    @Test
    void newEventIsStored() {
        GalleryEvent event = GalleryEvent.of(GalleryEvent.PHOTO_CREATED, "alice", "Sunset");

        assertTrue(service().record(event));

        assertEquals(1, stored.size());
        assertEquals("photo.created", stored.get(0).getEventType());
        assertEquals("alice", stored.get(0).getOwner());
    }

    @Test
    void sameEventDeliveredTwiceIsStoredOnce() {
        ActivityService service = service();
        GalleryEvent event = GalleryEvent.of(GalleryEvent.ALBUM_CREATED, "alice", "Trip");

        assertTrue(service.record(event));
        assertFalse(service.record(event));

        assertEquals(1, stored.size());
    }
}
