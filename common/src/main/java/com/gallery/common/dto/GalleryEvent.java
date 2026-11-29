package com.gallery.common.dto;

import java.time.Instant;
import java.util.UUID;

public record GalleryEvent(UUID eventId, String type, String owner, String subject, Instant occurredAt) {

    public static final String EXCHANGE = "gallery.events";
    public static final String QUEUE = "report.gallery-events";

    public static final String PHOTO_CREATED = "photo.created";
    public static final String PHOTO_DELETED = "photo.deleted";
    public static final String ALBUM_CREATED = "album.created";

    public static GalleryEvent of(String type, String owner, String subject) {
        return new GalleryEvent(UUID.randomUUID(), type, owner, subject, Instant.now());
    }
}
