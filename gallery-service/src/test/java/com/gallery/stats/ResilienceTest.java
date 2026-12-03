package com.gallery.stats;

import com.gallery.exception.CircuitOpenException;
import com.gallery.exception.GlobalExceptionHandler;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResilienceTest {

    private final Retry retry = Retry.of("t", RetryConfig.custom()
            .maxAttempts(3).waitDuration(Duration.ofMillis(1))
            .retryExceptions(ServiceUnavailableException.class).build());

    private final CircuitBreaker breaker = CircuitBreaker.of("t", CircuitBreakerConfig.custom()
            .slidingWindowSize(4).minimumNumberOfCalls(4).failureRateThreshold(50)
            .recordExceptions(ServiceUnavailableException.class)
            .ignoreExceptions(NotFoundException.class).build());

    private Supplier<String> failing(AtomicInteger calls, RuntimeException error) {
        return () -> {
            calls.incrementAndGet();
            throw error;
        };
    }

    @Test
    void transientErrorIsRetried() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> decorated = Retry.decorateSupplier(retry,
                failing(calls, new ServiceUnavailableException("down", null)));

        assertThrows(ServiceUnavailableException.class, decorated::get);
        assertEquals(3, calls.get());
    }

    @Test
    void notFoundIsNotRetried() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> decorated = Retry.decorateSupplier(retry, failing(calls, new NotFoundException("none")));

        assertThrows(NotFoundException.class, decorated::get);
        assertEquals(1, calls.get());
    }

    @Test
    void breakerOpensAndRejectsWithoutCallingService() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> decorated = CircuitBreaker.decorateSupplier(breaker,
                failing(calls, new ServiceUnavailableException("down", null)));

        for (int i = 0; i < 4; i++) {
            assertThrows(ServiceUnavailableException.class, decorated::get);
        }
        assertThrows(CallNotPermittedException.class, decorated::get);
        assertEquals(4, calls.get());
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
    }

    @Test
    void notFoundDoesNotOpenBreaker() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> decorated = CircuitBreaker.decorateSupplier(breaker, failing(calls, new NotFoundException("none")));

        for (int i = 0; i < 10; i++) {
            assertThrows(NotFoundException.class, decorated::get);
        }
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertEquals(10, calls.get());
    }

    @Test
    void fallbackConvertsToCircuitOpenException() {
        ResilientStatsSource source = new ResilientStatsSource(null);
        CallNotPermittedException cause = CallNotPermittedException.createCallNotPermittedException(breaker);

        assertThrows(CircuitOpenException.class, () -> source.rejectedCount("alice", cause));
    }

    @Test
    void circuitOpenIsMappedTo503() {
        var body = new GlobalExceptionHandler().circuitOpen(new CircuitOpenException("недоступний", null));

        assertEquals("недоступний", body.get("error"));
    }
}
