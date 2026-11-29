package com.gallery.report.controller;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.report.repository.ActivityEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityEventRepository repository;

    @GetMapping
    public List<GalleryEvent> all() {
        return repository.findAllByOrderByOccurredAtDesc().stream()
                .map(e -> new GalleryEvent(e.getEventId(), e.getEventType(), e.getOwner(), e.getSubject(), e.getOccurredAt()))
                .toList();
    }
}
