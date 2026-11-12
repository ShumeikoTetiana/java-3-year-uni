package com.gallery.service;

import com.gallery.model.DailyReport;
import com.gallery.repository.AlbumRepository;
import com.gallery.repository.DailyReportRepository;
import com.gallery.repository.PhotoRepository;
import com.gallery.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final DailyReportRepository reportRepository;
    private final PhotoRepository photoRepository;
    private final AlbumRepository albumRepository;
    private final TagRepository tagRepository;


    @Transactional
    public boolean generate(LocalDate date, String type) {
        if (reportRepository.existsByReportDateAndReportType(date, type)) {
            log.info("Report {} for {} already exists - skipped", type, date);
            return false;
        }
        DailyReport report = new DailyReport();
        report.setReportDate(date);
        report.setReportType(type);
        report.setPhotoCount(photoRepository.count());
        report.setAlbumCount(albumRepository.count());
        report.setTagCount(tagRepository.count());
        reportRepository.save(report);
        log.info("Report {} for {} created: photos={}, albums={}, tags={}",
                type, date, report.getPhotoCount(), report.getAlbumCount(), report.getTagCount());
        return true;
    }

    @Transactional
    public long deleteOlderThan(int days, LocalDate today) {
        long deleted = reportRepository.deleteByReportDateBefore(today.minusDays(days));
        log.info("Report cleanup: deleted {} reports older than {} days", deleted, days);
        return deleted;
    }
}
