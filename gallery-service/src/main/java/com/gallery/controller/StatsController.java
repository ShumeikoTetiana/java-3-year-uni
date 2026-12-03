package com.gallery.controller;

import com.gallery.annotation.CurrentUser;
import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.stats.ActivityLookup;
import com.gallery.stats.ReportLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final ReportLookup reportLookup;
    private final ActivityLookup activityLookup;

    @GetMapping("/report")
    public ReportDto report(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            @RequestParam(defaultValue = "DAILY") String type) {
        return reportLookup.getReport(date, type);
    }

    @GetMapping("/activity/count")
    public Map<String, Long> activityCount(@CurrentUser String username) {
        return Map.of("count", activityLookup.countByOwner(username));
    }

    @GetMapping("/activity")
    public List<GalleryEvent> activity(@CurrentUser String username) {
        return activityLookup.latestByOwner(username, 10);
    }
}
