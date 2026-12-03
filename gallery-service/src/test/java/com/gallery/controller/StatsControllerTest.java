package com.gallery.controller;

import com.gallery.common.dto.ReportDto;
import com.gallery.exception.GlobalExceptionHandler;
import com.gallery.exception.NotFoundException;
import com.gallery.exception.ServiceUnavailableException;
import com.gallery.resolver.CurrentUserArgumentResolver;
import com.gallery.stats.ActivityLookup;
import com.gallery.stats.ReportLookup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StatsControllerTest {

    private final ReportLookup reportLookup = mock(ReportLookup.class);
    private final ActivityLookup activityLookup = mock(ActivityLookup.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StatsController(reportLookup, activityLookup))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
                .build();
    }

    @Test
    void reportIsReturned() throws Exception {
        when(reportLookup.getReport(LocalDate.of(2026, 1, 1), "DAILY"))
                .thenReturn(new ReportDto(LocalDate.of(2026, 1, 1), "DAILY", 3, 2, 1));

        mvc.perform(get("/api/stats/report").param("date", "2026-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoCount").value(3));
    }

    @Test
    void notFoundGives404() throws Exception {
        when(reportLookup.getReport(LocalDate.of(2026, 1, 1), "DAILY")).thenThrow(new NotFoundException("none"));

        mvc.perform(get("/api/stats/report").param("date", "2026-01-01")).andExpect(status().isNotFound());
    }

    @Test
    void unavailableGives503() throws Exception {
        when(activityLookup.countByOwner("alice")).thenThrow(new ServiceUnavailableException("down", null));

        mvc.perform(get("/api/stats/activity/count").principal(() -> "alice")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void countIsReturned() throws Exception {
        when(activityLookup.countByOwner("alice")).thenReturn(4L);

        mvc.perform(get("/api/stats/activity/count").principal(() -> "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(4));
    }
}
