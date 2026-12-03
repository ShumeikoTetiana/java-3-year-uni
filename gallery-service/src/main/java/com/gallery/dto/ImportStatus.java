package com.gallery.dto;

public record ImportStatus(Long executionId, String status, String exitCode,
                           long read, long write, long filter, long skip) {}
