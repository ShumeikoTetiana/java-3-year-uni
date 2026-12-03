package com.gallery.pdf;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AlbumCardData {
    private final String title;
    private final String owner;
    private final String generatedAt;
    private final List<PhotoRow> rows;
    private final int photoCount;
    private final int publicCount;
    private final int sharedCount;
    private final int privateCount;
}
