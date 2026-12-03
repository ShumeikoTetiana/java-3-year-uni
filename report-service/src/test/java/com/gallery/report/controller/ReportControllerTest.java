package com.gallery.report.controller;

import com.gallery.common.dto.ReportDto;
import com.gallery.report.repository.DailyReportRepository;
import com.gallery.report.service.StatsQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportControllerTest {

    private final StatsQueryService queries = mock(StatsQueryService.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ReportController(mock(DailyReportRepository.class), queries)).build();

    @Test
    void existingReportIsReturned() throws Exception {
        when(queries.findReport(LocalDate.of(2026, 1, 1), "DAILY"))
                .thenReturn(Optional.of(new ReportDto(LocalDate.of(2026, 1, 1), "DAILY", 3, 2, 1)));

        mvc.perform(get("/api/reports/2026-01-01/DAILY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoCount").value(3));
    }

    @Test
    void missingReportGives404() throws Exception {
        when(queries.findReport(LocalDate.of(2026, 1, 2), "DAILY")).thenReturn(Optional.empty());

        mvc.perform(get("/api/reports/2026-01-02/DAILY")).andExpect(status().isNotFound());
    }
}
