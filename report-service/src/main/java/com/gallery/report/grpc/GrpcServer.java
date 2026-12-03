package com.gallery.report.grpc;

import com.gallery.report.service.StatsQueryService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class GrpcServer implements SmartLifecycle {

    private final Server server;

    public GrpcServer(StatsQueryService queries, int port) {
        this.server = ServerBuilder.forPort(port).addService(new StatsGrpcService(queries)).build();
    }

    @Override
    public void start() {
        try {
            server.start();
            log.info("gRPC server started on port {}", server.getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot start gRPC server", e);
        }
    }

    @Override
    public void stop() {
        server.shutdown();
        try {
            server.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("gRPC server stopped");
    }

    @Override
    public boolean isRunning() {
        return !server.isShutdown() && !server.isTerminated() && started();
    }

    private boolean started() {
        try {
            return server.getPort() > 0;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public int getPort() {
        return server.getPort();
    }
}
