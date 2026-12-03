package com.gallery.report.controller;

import com.gallery.common.dto.ReportDto;
import com.gallery.report.repository.DailyReportRepository;
import com.gallery.report.service.StatsQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final DailyReportRepository repository;
    private final StatsQueryService queries;

    @GetMapping
    public List<ReportDto> all() {
        return repository.findAll().stream()
                .map(r -> new ReportDto(r.getReportDate(), r.getReportType(),
                        r.getPhotoCount(), r.getAlbumCount(), r.getTagCount()))
                .toList();
    }

    @GetMapping("/{date}/{type}")
    public ResponseEntity<ReportDto> byDateAndType(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @PathVariable String type) {
        return queries.findReport(date, type).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
