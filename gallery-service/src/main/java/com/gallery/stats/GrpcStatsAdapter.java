package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.contracts.stats.ActivityItem;
import com.gallery.contracts.stats.CountActivityRequest;
import com.gallery.contracts.stats.GetReportRequest;
import com.gallery.contracts.stats.ListActivityRequest;
import com.gallery.contracts.stats.ReportReply;
import com.gallery.contracts.stats.StatsServiceGrpc;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class GrpcStatsAdapter implements StatsSource, AutoCloseable {

    private final ManagedChannel channel;
    private final StatsServiceGrpc.StatsServiceBlockingStub stub;
    private final long deadlineMs;

    public GrpcStatsAdapter(String target, long deadlineMs) {
        this.channel = ManagedChannelBuilder.forTarget(target).usePlaintext().build();
        this.stub = StatsServiceGrpc.newBlockingStub(channel);
        this.deadlineMs = deadlineMs;
    }

    @Override
    public ReportDto getReport(LocalDate date, String type) {
        ReportReply r = call(s -> s.getReport(GetReportRequest.newBuilder().setDate(date.toString()).setType(type).build()));
        return new ReportDto(LocalDate.parse(r.getDate()), r.getType(), r.getPhotoCount(), r.getAlbumCount(), r.getTagCount());
    }

    @Override
    public long countByOwner(String owner) {
        return call(s -> s.countActivity(CountActivityRequest.newBuilder().setOwner(owner).build())).getCount();
    }

    @Override
    public List<GalleryEvent> latestByOwner(String owner, int limit) {
        List<ActivityItem> items = call(s -> s.listActivity(
                ListActivityRequest.newBuilder().setOwner(owner).setLimit(limit).build())).getItemsList();
        return items.stream()
                .map(i -> new GalleryEvent(UUID.fromString(i.getEventId()), i.getType(), i.getOwner(),
                        i.getSubject(), Instant.parse(i.getOccurredAt())))
                .toList();
    }

    private <T> T call(Function<StatsServiceGrpc.StatsServiceBlockingStub, T> request) {
        try {
            return request.apply(stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS));
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new NotFoundException("Not found in report-service");
            }
            throw new ServiceUnavailableException("report-service is unavailable", e);
        }
    }

    @Override
    public void close() {
        channel.shutdown();
    }
}
