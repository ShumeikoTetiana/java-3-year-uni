package com.gallery.report.grpc;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.contracts.stats.ActivityItem;
import com.gallery.contracts.stats.CountActivityReply;
import com.gallery.contracts.stats.CountActivityRequest;
import com.gallery.contracts.stats.GetReportRequest;
import com.gallery.contracts.stats.ListActivityReply;
import com.gallery.contracts.stats.ListActivityRequest;
import com.gallery.contracts.stats.ReportReply;
import com.gallery.contracts.stats.StatsServiceGrpc;
import com.gallery.report.service.StatsQueryService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

@RequiredArgsConstructor
public class StatsGrpcService extends StatsServiceGrpc.StatsServiceImplBase {

    private final StatsQueryService queries;

    @Override
    public void getReport(GetReportRequest request, StreamObserver<ReportReply> observer) {
        LocalDate date;
        try {
            date = LocalDate.parse(request.getDate());
        } catch (DateTimeParseException e) {
            observer.onError(Status.INVALID_ARGUMENT.withDescription("Invalid date").asRuntimeException());
            return;
        }
        queries.findReport(date, request.getType()).ifPresentOrElse(
                r -> {
                    observer.onNext(ReportReply.newBuilder()
                            .setDate(r.reportDate().toString())
                            .setType(r.reportType())
                            .setPhotoCount(r.photoCount())
                            .setAlbumCount(r.albumCount())
                            .setTagCount(r.tagCount())
                            .build());
                    observer.onCompleted();
                },
                () -> observer.onError(Status.NOT_FOUND.withDescription("Report not found").asRuntimeException()));
    }

    @Override
    public void countActivity(CountActivityRequest request, StreamObserver<CountActivityReply> observer) {
        observer.onNext(CountActivityReply.newBuilder().setCount(queries.countActivity(request.getOwner())).build());
        observer.onCompleted();
    }

    @Override
    public void listActivity(ListActivityRequest request, StreamObserver<ListActivityReply> observer) {
        ListActivityReply.Builder reply = ListActivityReply.newBuilder();
        for (GalleryEvent e : queries.latestActivity(request.getOwner(), request.getLimit())) {
            reply.addItems(ActivityItem.newBuilder()
                    .setEventId(e.eventId().toString())
                    .setType(e.type())
                    .setOwner(e.owner())
                    .setSubject(Objects.toString(e.subject(), ""))
                    .setOccurredAt(e.occurredAt().toString())
                    .build());
        }
        observer.onNext(reply.build());
        observer.onCompleted();
    }
}
