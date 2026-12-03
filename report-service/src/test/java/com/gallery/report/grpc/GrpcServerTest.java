package com.gallery.report.grpc;

import com.gallery.common.dto.ReportDto;
import com.gallery.contracts.stats.CountActivityRequest;
import com.gallery.contracts.stats.GetReportRequest;
import com.gallery.contracts.stats.ReportReply;
import com.gallery.contracts.stats.StatsServiceGrpc;
import com.gallery.report.service.StatsQueryService;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GrpcServerTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(GrpcServerConfig.class)
            .withBean(StatsQueryService.class, () -> mock(StatsQueryService.class));

    @Test
    void serverIsDisabledByDefault() {
        runner.withPropertyValues("gallery.grpc.server.port=0")
                .run(context -> assertFalse(context.containsBean("grpcServer")));
    }

    @Test
    void enabledServerAnswersAndReturnsNotFound() {
        StatsQueryService queries = mock(StatsQueryService.class);
        when(queries.findReport(LocalDate.of(2026, 1, 1), "DAILY"))
                .thenReturn(Optional.of(new ReportDto(LocalDate.of(2026, 1, 1), "DAILY", 3, 2, 1)));
        when(queries.findReport(LocalDate.of(2026, 1, 2), "DAILY")).thenReturn(Optional.empty());
        when(queries.countActivity("alice")).thenReturn(5L);

        new ApplicationContextRunner()
                .withUserConfiguration(GrpcServerConfig.class)
                .withBean(StatsQueryService.class, () -> queries)
                .withPropertyValues("gallery.grpc.server.enabled=true", "gallery.grpc.server.port=0")
                .run(context -> {
                    GrpcServer server = context.getBean(GrpcServer.class);
                    assertTrue(server.isRunning());
                    ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                            .usePlaintext().build();
                    try {
                        StatsServiceGrpc.StatsServiceBlockingStub stub = StatsServiceGrpc.newBlockingStub(channel);

                        ReportReply reply = stub.getReport(GetReportRequest.newBuilder()
                                .setDate("2026-01-01").setType("DAILY").build());
                        assertEquals(3, reply.getPhotoCount());
                        assertEquals(5, stub.countActivity(CountActivityRequest.newBuilder().setOwner("alice").build()).getCount());

                        StatusRuntimeException e = assertThrows(StatusRuntimeException.class, () -> stub.getReport(
                                GetReportRequest.newBuilder().setDate("2026-01-02").setType("DAILY").build()));
                        assertEquals(Status.Code.NOT_FOUND, e.getStatus().getCode());
                    } finally {
                        channel.shutdownNow();
                    }
                });
    }
}
