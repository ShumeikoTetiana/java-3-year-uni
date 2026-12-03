package com.gallery.pdf;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PhotosReportData {
    private final String title;
    private final String generatedAt;
    private final List<PhotoRow> rows;
    private final int total;
}
