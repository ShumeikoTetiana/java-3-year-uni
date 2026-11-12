package com.gallery.repository;

import com.gallery.model.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {
    boolean existsByReportDateAndReportType(LocalDate reportDate, String reportType);

    long deleteByReportDateBefore(LocalDate date);
}
