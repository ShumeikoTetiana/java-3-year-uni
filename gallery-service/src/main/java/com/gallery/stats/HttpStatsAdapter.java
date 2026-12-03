package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class HttpStatsAdapter implements StatsSource {

    private final StatsHttpApi api;

    @Override
    public ReportDto getReport(LocalDate date, String type) {
        return call(() -> api.report(date.toString(), type));
    }

    @Override
    public long countByOwner(String owner) {
        Long count = call(() -> api.count(owner));
        return count == null ? 0 : count;
    }

    @Override
    public List<GalleryEvent> latestByOwner(String owner, int limit) {
        return call(() -> api.latest(owner, limit));
    }

    private <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Not found in report-service");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("report-service is unavailable", e);
        }
    }
}
