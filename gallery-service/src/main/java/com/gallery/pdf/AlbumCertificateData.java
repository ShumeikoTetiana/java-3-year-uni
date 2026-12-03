package com.gallery.pdf;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AlbumCertificateData {
    private final String number;
    private final String title;
    private final String owner;
    private final String createdAt;
    private final String generatedAt;
    private final int photoCount;
    private final int publicCount;
}
