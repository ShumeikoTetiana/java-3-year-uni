package com.gallery.common.dto;

public record ProcessingReport(Long photoId, String thumbnail, String scanResult, long tookMs) {
}
