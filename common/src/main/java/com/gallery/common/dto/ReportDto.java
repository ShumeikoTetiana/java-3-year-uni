package com.gallery.common.dto;

import java.time.LocalDate;

public record ReportDto(LocalDate reportDate, String reportType, long photoCount, long albumCount, long tagCount) {
}
