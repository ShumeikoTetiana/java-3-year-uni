package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;

import java.util.List;

public interface ActivityLookup {
    long countByOwner(String owner);

    List<GalleryEvent> latestByOwner(String owner, int limit);
}
