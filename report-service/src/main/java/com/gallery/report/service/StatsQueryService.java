package com.gallery.report.service;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.report.repository.ActivityEventRepository;
import com.gallery.report.repository.DailyReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatsQueryService {

    private final DailyReportRepository reports;
    private final ActivityEventRepository activity;

    public Optional<ReportDto> findReport(LocalDate date, String type) {
        return reports.findByReportDateAndReportType(date, type)
                .map(r -> new ReportDto(r.getReportDate(), r.getReportType(),
                        r.getPhotoCount(), r.getAlbumCount(), r.getTagCount()));
    }

    public long countActivity(String owner) {
        return activity.countByOwner(owner);
    }

    public List<GalleryEvent> latestActivity(String owner, int limit) {
        return activity.findByOwnerOrderByOccurredAtDesc(owner, PageRequest.of(0, Math.max(1, limit))).stream()
                .map(e -> new GalleryEvent(e.getEventId(), e.getEventType(), e.getOwner(), e.getSubject(), e.getOccurredAt()))
                .toList();
    }
}
