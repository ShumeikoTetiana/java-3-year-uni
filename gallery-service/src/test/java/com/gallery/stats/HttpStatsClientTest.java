package com.gallery.stats;

import com.gallery.config.StatsClientConfig;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpStatsClientTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String start(int status, String body, long delayMs) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            if (bytes.length > 0) {
                exchange.getResponseBody().write(bytes);
            }
            exchange.close();
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort();
    }

    private StatsSource client(String baseUrl, int readTimeoutMs) {
        return new StatsClientConfig().statsSource("http", baseUrl, 500, readTimeoutMs, "localhost:1", 500);
    }

    @Test
    void successfulResponseIsMapped() throws IOException {
        StatsSource client = client(start(200, "7", 0), 1000);

        assertEquals(7, client.countByOwner("alice"));
    }

    @Test
    void http404BecomesNotFoundException() throws IOException {
        StatsSource client = client(start(404, "", 0), 1000);

        assertThrows(NotFoundException.class, () -> client.getReport(LocalDate.of(2026, 1, 1), "DAILY"));
    }

    @Test
    void http500BecomesServiceUnavailableException() throws IOException {
        StatsSource client = client(start(500, "{}", 0), 1000);

        assertThrows(ServiceUnavailableException.class, () -> client.countByOwner("alice"));
    }

    @Test
    void readTimeoutBecomesServiceUnavailableException() throws IOException {
        StatsSource client = client(start(200, "7", 1500), 200);

        assertThrows(ServiceUnavailableException.class, () -> client.countByOwner("alice"));
    }

    @Test
    void connectionRefusedBecomesServiceUnavailableException() {
        StatsSource client = client("http://localhost:1", 500);

        assertThrows(ServiceUnavailableException.class, () -> client.countByOwner("alice"));
    }
}
