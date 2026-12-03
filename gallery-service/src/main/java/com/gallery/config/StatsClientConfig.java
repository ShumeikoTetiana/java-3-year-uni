package com.gallery.config;

import com.gallery.stats.GrpcStatsAdapter;
import com.gallery.stats.HttpStatsAdapter;
import com.gallery.stats.StatsHttpApi;
import com.gallery.stats.StatsSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

@Slf4j
@Configuration
public class StatsClientConfig {

    @Bean
    public StatsSource statsSource(
            @Value("${gallery.stats.client}") String client,
            @Value("${gallery.stats.http.base-url}") String baseUrl,
            @Value("${gallery.stats.http.connect-timeout-ms}") int connectTimeoutMs,
            @Value("${gallery.stats.http.read-timeout-ms}") int readTimeoutMs,
            @Value("${gallery.stats.grpc.target}") String grpcTarget,
            @Value("${gallery.stats.grpc.deadline-ms}") long deadlineMs) {
        log.info("Stats client adapter: {}", client);
        return switch (client) {
            case "http" -> httpAdapter(baseUrl, connectTimeoutMs, readTimeoutMs);
            case "grpc" -> new GrpcStatsAdapter(grpcTarget, deadlineMs);
            default -> throw new IllegalStateException("Unknown gallery.stats.client: '" + client + "' (use http or grpc)");
        };
    }

    private StatsSource httpAdapter(String baseUrl, int connectTimeoutMs, int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        RestClient restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        StatsHttpApi api = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build().createClient(StatsHttpApi.class);
        return new HttpStatsAdapter(api);
    }
}
