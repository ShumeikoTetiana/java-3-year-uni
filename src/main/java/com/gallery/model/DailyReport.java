package com.gallery.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** ЛР6: щоденний звіт зі статистикою галереї; унікальний за (дата, тип). */
@Entity
@Table(name = "daily_reports")
@Getter
@Setter
public class DailyReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(name = "report_type", nullable = false)
    private String reportType;

    @Column(name = "photo_count", nullable = false)
    private long photoCount;

    @Column(name = "album_count", nullable = false)
    private long albumCount;

    @Column(name = "tag_count", nullable = false)
    private long tagCount;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
