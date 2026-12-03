package com.gallery.pdf;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PhotoRow {
    private final int number;
    private final String title;
    private final String owner;
    private final String access;
    private final String tags;
    private final String createdAt;
}
