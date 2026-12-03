package com.gallery.controller;

import com.gallery.dto.HistoryEntry;
import com.gallery.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {
    private final HistoryService historyService;

    @GetMapping("/{entity}/{id}")
    public List<HistoryEntry> history(@PathVariable String entity, @PathVariable Long id) {
        return historyService.history(entity, id);
    }
}
