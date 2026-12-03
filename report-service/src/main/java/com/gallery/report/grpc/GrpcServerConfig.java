package com.gallery.report.grpc;

import com.gallery.report.service.StatsQueryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "gallery.grpc.server.enabled", havingValue = "true")
public class GrpcServerConfig {

    @Bean
    public GrpcServer grpcServer(StatsQueryService queries, @Value("${gallery.grpc.server.port}") int port) {
        return new GrpcServer(queries, port);
    }
}
