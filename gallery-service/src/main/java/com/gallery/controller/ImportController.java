package com.gallery.controller;

import com.gallery.annotation.CurrentUser;
import com.gallery.batch.ImportService;
import com.gallery.dto.ImportStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {
    private final ImportService importService;

    @PostMapping("/albums")
    public ResponseEntity<Map<String, Object>> start(@RequestParam String file,
                                                     @RequestParam(defaultValue = "false") boolean force,
                                                     @CurrentUser String username) {
        long executionId = importService.start(file, force, username);
        return ResponseEntity.accepted().body(Map.of("executionId", executionId));
    }

    @GetMapping("/{executionId}")
    public ImportStatus status(@PathVariable long executionId) {
        return importService.status(executionId);
    }
}
