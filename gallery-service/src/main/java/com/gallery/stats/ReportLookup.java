package com.gallery.stats;

import com.gallery.common.dto.ReportDto;

import java.time.LocalDate;

public interface ReportLookup {
    ReportDto getReport(LocalDate date, String type);
}
