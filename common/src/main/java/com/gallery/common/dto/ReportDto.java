package com.gallery.common.dto;

import java.time.LocalDate;

/** Спільний DTO: щоденний звіт зі статистикою галереї. */
public record ReportDto(LocalDate reportDate, String reportType, long photoCount, long albumCount, long tagCount) {
}
