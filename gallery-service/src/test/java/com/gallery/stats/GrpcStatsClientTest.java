package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import com.gallery.contracts.stats.ActivityItem;
import com.gallery.contracts.stats.CountActivityReply;
import com.gallery.contracts.stats.CountActivityRequest;
import com.gallery.contracts.stats.GetReportRequest;
import com.gallery.contracts.stats.ListActivityReply;
import com.gallery.contracts.stats.ListActivityRequest;
import com.gallery.contracts.stats.ReportReply;
import com.gallery.contracts.stats.StatsServiceGrpc;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GrpcStatsClientTest {

    static class FakeStats extends StatsServiceGrpc.StatsServiceImplBase {
        volatile long delayMs = 0;

        private void pause() {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override
        public void getReport(GetReportRequest request, StreamObserver<ReportReply> observer) {
            pause();
            if (request.getType().equals("MISSING")) {
                observer.onError(Status.NOT_FOUND.asRuntimeException());
                return;
            }
            observer.onNext(ReportReply.newBuilder().setDate(request.getDate()).setType(request.getType())
                    .setPhotoCount(3).setAlbumCount(2).setTagCount(1).build());
            observer.onCompleted();
        }

        @Override
        public void countActivity(CountActivityRequest request, StreamObserver<CountActivityReply> observer) {
            pause();
            if (request.getOwner().equals("broken")) {
                observer.onError(Status.INTERNAL.asRuntimeException());
                return;
            }
            observer.onNext(CountActivityReply.newBuilder().setCount(7).build());
            observer.onCompleted();
        }

        @Override
        public void listActivity(ListActivityRequest request, StreamObserver<ListActivityReply> observer) {
            observer.onNext(ListActivityReply.newBuilder().addItems(ActivityItem.newBuilder()
                    .setEventId("7e6b9bb0-ffd6-4bac-9895-e6866718ae77").setType("photo.created")
                    .setOwner(request.getOwner()).setSubject("Sunset").setOccurredAt("2026-11-29T21:00:00Z")).build());
            observer.onCompleted();
        }
    }

    private final FakeStats fake = new FakeStats();
    private Server server;
    private GrpcStatsAdapter adapter;

    @BeforeEach
    void setUp() throws IOException {
        server = ServerBuilder.forPort(0).addService(fake).build().start();
        adapter = new GrpcStatsAdapter("localhost:" + server.getPort(), 300);
    }

    @AfterEach
    void tearDown() {
        adapter.close();
        server.shutdownNow();
    }

    @Test
    void reportIsMapped() {
        ReportDto report = adapter.getReport(LocalDate.of(2026, 1, 1), "DAILY");

        assertEquals(new ReportDto(LocalDate.of(2026, 1, 1), "DAILY", 3, 2, 1), report);
    }

    @Test
    void countAndListAreMapped() {
        assertEquals(7, adapter.countByOwner("alice"));
        List<GalleryEvent> events = adapter.latestByOwner("alice", 5);
        assertEquals(1, events.size());
        assertEquals(UUID.fromString("7e6b9bb0-ffd6-4bac-9895-e6866718ae77"), events.get(0).eventId());
        assertEquals("Sunset", events.get(0).subject());
    }

    @Test
    void notFoundStatusBecomesNotFoundException() {
        assertThrows(NotFoundException.class, () -> adapter.getReport(LocalDate.of(2026, 1, 1), "MISSING"));
    }

    @Test
    void otherStatusBecomesServiceUnavailableException() {
        assertThrows(ServiceUnavailableException.class, () -> adapter.countByOwner("broken"));
    }

    @Test
    void deadlineExceededBecomesServiceUnavailableException() {
        fake.delayMs = 1000;

        assertThrows(ServiceUnavailableException.class, () -> adapter.countByOwner("alice"));
    }

    @Test
    void unreachableServerBecomesServiceUnavailableException() {
        try (GrpcStatsAdapter unreachable = new GrpcStatsAdapter("localhost:1", 300)) {
            assertThrows(ServiceUnavailableException.class, () -> unreachable.countByOwner("alice"));
        }
    }
}
