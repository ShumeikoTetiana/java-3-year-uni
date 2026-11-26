package com.gallery.report.controller;

import com.gallery.common.dto.ReportDto;
import com.gallery.report.repository.DailyReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final DailyReportRepository repository;

    @GetMapping
    public List<ReportDto> all() {
        return repository.findAll().stream()
                .map(r -> new ReportDto(r.getReportDate(), r.getReportType(),
                        r.getPhotoCount(), r.getAlbumCount(), r.getTagCount()))
                .toList();
    }
}
