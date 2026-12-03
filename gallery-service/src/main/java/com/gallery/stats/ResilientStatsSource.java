package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.exception.CircuitOpenException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Primary
@Component
public class ResilientStatsSource implements StatsSource {
    private static final String MESSAGE = "Сервіс звітів тимчасово недоступний, спробуйте пізніше";

    private final StatsSource delegate;

    public ResilientStatsSource(@Qualifier("statsSource") StatsSource delegate) {
        this.delegate = delegate;
    }

    @Override
    @io.github.resilience4j.retry.annotation.Retry(name = "stats")
    @CircuitBreaker(name = "stats", fallbackMethod = "rejectedReport")
    public ReportDto getReport(LocalDate date, String type) {
        return delegate.getReport(date, type);
    }

    @Override
    @io.github.resilience4j.retry.annotation.Retry(name = "stats")
    @CircuitBreaker(name = "stats", fallbackMethod = "rejectedCount")
    public long countByOwner(String owner) {
        return delegate.countByOwner(owner);
    }

    @Override
    @io.github.resilience4j.retry.annotation.Retry(name = "stats")
    @CircuitBreaker(name = "stats", fallbackMethod = "rejectedLatest")
    public List<GalleryEvent> latestByOwner(String owner, int limit) {
        return delegate.latestByOwner(owner, limit);
    }

    public ReportDto rejectedReport(LocalDate date, String type, CallNotPermittedException e) {
        throw new CircuitOpenException(MESSAGE, e);
    }

    public long rejectedCount(String owner, CallNotPermittedException e) {
        throw new CircuitOpenException(MESSAGE, e);
    }

    public List<GalleryEvent> rejectedLatest(String owner, int limit, CallNotPermittedException e) {
        throw new CircuitOpenException(MESSAGE, e);
    }
}
