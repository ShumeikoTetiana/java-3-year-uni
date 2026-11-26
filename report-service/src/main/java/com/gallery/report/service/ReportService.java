package com.gallery.report.service;

import com.gallery.report.model.DailyReport;
import com.gallery.report.repository.DailyReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final DailyReportRepository reportRepository;
    private final JdbcTemplate jdbc; // сервіс лише ЧИТАЄ кількість рядків; сутностей галереї тут немає

    @Transactional
    public boolean generate(LocalDate date, String type) {
        if (reportRepository.existsByReportDateAndReportType(date, type)) {
            log.info("Report {} for {} already exists - skipped", type, date);
            return false;
        }
        DailyReport report = new DailyReport();
        report.setReportDate(date);
        report.setReportType(type);
        report.setPhotoCount(count("photos"));
        report.setAlbumCount(count("albums"));
        report.setTagCount(count("tags"));
        reportRepository.save(report);
        log.info("Report {} for {} created: photos={}, albums={}, tags={}",
                type, date, report.getPhotoCount(), report.getAlbumCount(), report.getTagCount());
        return true;
    }

    private long count(String table) { // table — лише константа з коду, не ввід користувача
        Long n = jdbc.queryForObject("select count(*) from " + table, Long.class);
        return n == null ? 0 : n;
    }

    @Transactional
    public long deleteOlderThan(int days, LocalDate today) {
        long deleted = reportRepository.deleteByReportDateBefore(today.minusDays(days));
        log.info("Report cleanup: deleted {} reports older than {} days", deleted, days);
        return deleted;
    }
}
