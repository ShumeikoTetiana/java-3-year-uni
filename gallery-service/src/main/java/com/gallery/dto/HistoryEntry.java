package com.gallery.dto;

import java.time.Instant;
import java.util.Map;

public record HistoryEntry(long revision, Instant revisionTime, String author, String operation,
                           Map<String, Object> data) {}
