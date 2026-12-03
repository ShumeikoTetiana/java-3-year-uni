package com.gallery.report.repository;

import com.gallery.report.model.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {
    boolean existsByReportDateAndReportType(LocalDate reportDate, String reportType);

    long deleteByReportDateBefore(LocalDate date);

    Optional<DailyReport> findByReportDateAndReportType(LocalDate reportDate, String reportType);
}
