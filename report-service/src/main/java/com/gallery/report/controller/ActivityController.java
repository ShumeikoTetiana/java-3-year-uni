package com.gallery.report.controller;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.report.repository.ActivityEventRepository;
import com.gallery.report.service.StatsQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityEventRepository repository;
    private final StatsQueryService queries;

    @GetMapping
    public List<GalleryEvent> all() {
        return repository.findAllByOrderByOccurredAtDesc().stream()
                .map(e -> new GalleryEvent(e.getEventId(), e.getEventType(), e.getOwner(), e.getSubject(), e.getOccurredAt()))
                .toList();
    }

    @GetMapping("/count")
    public long count(@RequestParam String owner) {
        return queries.countActivity(owner);
    }

    @GetMapping("/latest")
    public List<GalleryEvent> latest(@RequestParam String owner, @RequestParam(defaultValue = "10") int limit) {
        return queries.latestActivity(owner, limit);
    }
}
