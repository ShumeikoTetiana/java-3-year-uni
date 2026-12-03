package com.gallery.stats;

import com.gallery.config.StatsClientConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatsClientConfigTest {

    private final StatsClientConfig config = new StatsClientConfig();

    @Test
    void httpValueSelectsHttpAdapter() {
        assertInstanceOf(HttpStatsAdapter.class,
                config.statsSource("http", "http://localhost:8081", 1000, 2000, "localhost:9090", 2000));
    }

    @Test
    void grpcValueSelectsGrpcAdapter() throws Exception {
        StatsSource source = config.statsSource("grpc", "http://localhost:8081", 1000, 2000, "localhost:9090", 2000);

        assertInstanceOf(GrpcStatsAdapter.class, source);
        ((GrpcStatsAdapter) source).close();
    }

    @Test
    void unknownValueFailsFast() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> config.statsSource("soap", "http://localhost:8081", 1000, 2000, "localhost:9090", 2000));

        assertTrue(e.getMessage().contains("soap"));
    }
}
