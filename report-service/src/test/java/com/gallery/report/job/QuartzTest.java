package com.gallery.report.job;

import com.gallery.report.config.QuartzConfig;
import com.gallery.report.model.DailyReport;
import com.gallery.report.repository.DailyReportRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import com.gallery.report.service.ReportService;
import org.junit.jupiter.api.Test;
import org.quartz.CronTrigger;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.quartz.impl.JobExecutionContextImpl;
import org.quartz.spi.OperableTrigger;
import org.quartz.spi.TriggerFiredBundle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class QuartzTest {

    private final QuartzConfig config = new QuartzConfig();
    private final JobDetail statsDetail = config.statsReportJobDetail();
    private final JobDetail cleanupDetail = config.reportCleanupJobDetail();
    private final Trigger daily = config.statsDailyTrigger();
    private final Trigger demo = config.statsDemoTrigger();
    private final Trigger cleanup = config.reportCleanupTrigger("0 0 3 * * ?");

    private JobExecutionContext context(JobDetail detail, Trigger trigger) {
        TriggerFiredBundle bundle = new TriggerFiredBundle(detail, (OperableTrigger) trigger, null,
                false, new Date(), new Date(), null, null);
        return new JobExecutionContextImpl(null, bundle, null);
    }


    @Test
    void triggersPointToJobsByJobKeyAndHaveNameAndGroup() {
        assertEquals(QuartzConfig.STATS_JOB, daily.getJobKey());
        assertEquals(QuartzConfig.STATS_JOB, demo.getJobKey());
        assertEquals(QuartzConfig.CLEANUP_JOB, cleanup.getJobKey());
        for (Trigger t : List.of(daily, demo, cleanup)) {
            assertNotNull(t.getKey().getName());
            assertEquals("gallery", t.getKey().getGroup());
        }
        assertEquals("statsReport", statsDetail.getKey().getName());
        assertEquals("gallery", cleanupDetail.getKey().getGroup());
    }

    @Test
    void oneJobHasTwoTriggers() {
        long forStats = List.of(daily, demo, cleanup).stream()
                .filter(t -> t.getJobKey().equals(QuartzConfig.STATS_JOB)).count();
        assertEquals(2, forStats);
    }

    @Test
    void triggerDataOverridesJobDefaults() {
        assertEquals("DAILY", context(statsDetail, daily).getMergedJobDataMap().getString("reportType")); // default
        assertEquals("DEMO", context(statsDetail, demo).getMergedJobDataMap().getString("reportType"));   // override
        Trigger withRetention = org.quartz.TriggerBuilder.newTrigger().forJob(QuartzConfig.CLEANUP_JOB)
                .usingJobData("other", "x").build();
        assertEquals(30, context(cleanupDetail, withRetention).getMergedJobDataMap().getInt("retentionDays"));
    }

    @Test
    void everyTriggerHasExplicitMisfireInstruction() {
        assertEquals(CronTrigger.MISFIRE_INSTRUCTION_FIRE_ONCE_NOW, daily.getMisfireInstruction());
        assertEquals(SimpleTrigger.MISFIRE_INSTRUCTION_RESCHEDULE_NEXT_WITH_EXISTING_COUNT, demo.getMisfireInstruction());
        assertEquals(CronTrigger.MISFIRE_INSTRUCTION_DO_NOTHING, cleanup.getMisfireInstruction());
    }

    @Test
    void cronTriggersHaveExplicitTimeZone() {
        assertEquals("Europe/Kyiv", ((CronTrigger) daily).getTimeZone().getID());
        assertEquals("Europe/Kyiv", ((CronTrigger) cleanup).getTimeZone().getID());
    }

    @Test
    void jobsForbidConcurrentExecution() {
        assertTrue(StatsReportJob.class.isAnnotationPresent(DisallowConcurrentExecution.class));
        assertTrue(ReportCleanupJob.class.isAnnotationPresent(DisallowConcurrentExecution.class));
    }


    @Test
    void jobReadsParamsAndMakesSingleServiceCall() throws Exception {
        ReportService service = mock(ReportService.class);
        new StatsReportJob(service).execute(context(statsDetail, demo));
        verify(service).generate(any(LocalDate.class), eq("DEMO"));
        verifyNoMoreInteractions(service);
    }

    @Test
    void missingParameterGivesExplicitError() {
        ReportService service = mock(ReportService.class);
        JobDetail noParams = org.quartz.JobBuilder.newJob(StatsReportJob.class).withIdentity("x", "y").build();
        Trigger plain = org.quartz.TriggerBuilder.newTrigger().build();
        JobExecutionException e = assertThrows(JobExecutionException.class,
                () -> new StatsReportJob(service).execute(context(noParams, plain)));
        assertTrue(e.getMessage().contains("reportType"));
        verifyNoInteractions(service);
    }


    @Test
    void failureIsRecordedWithoutImmediateRefire() {
        ReportService service = mock(ReportService.class);
        when(service.generate(any(), anyString())).thenThrow(new IllegalStateException("db down"));
        JobExecutionException e = assertThrows(JobExecutionException.class,
                () -> new StatsReportJob(service).execute(context(statsDetail, daily)));
        assertFalse(e.refireImmediately(), "no endless retry loop - wait for next scheduled run");
        assertInstanceOf(IllegalStateException.class, e.getCause());
        verify(service, times(1)).generate(any(), anyString()); // рівно одна спроба
    }

    @Test
    void cleanupFailureIsAlsoNotRefired() {
        ReportService service = mock(ReportService.class);
        when(service.deleteOlderThan(anyInt(), any())).thenThrow(new IllegalStateException("x"));
        JobExecutionException e = assertThrows(JobExecutionException.class,
                () -> new ReportCleanupJob(service).execute(context(cleanupDetail, cleanup)));
        assertFalse(e.refireImmediately());
    }

    private final List<LocalDate> storedDates = new ArrayList<>();
    private final List<String> storedKeys = new ArrayList<>();

    private ReportService serviceWithFakeRepo() {
        DailyReportRepository repo = mock(DailyReportRepository.class);
        when(repo.existsByReportDateAndReportType(any(), anyString()))
                .thenAnswer(i -> storedKeys.contains(i.getArgument(0) + "|" + i.getArgument(1)));
        when(repo.save(any(DailyReport.class))).thenAnswer(i -> {
            DailyReport r = i.getArgument(0);
            storedKeys.add(r.getReportDate() + "|" + r.getReportType());
            storedDates.add(r.getReportDate());
            return r;
        });
        when(repo.deleteByReportDateBefore(any())).thenAnswer(i -> {
            LocalDate limit = i.getArgument(0);
            long n = storedDates.stream().filter(d -> d.isBefore(limit)).count();
            storedDates.removeIf(d -> d.isBefore(limit));
            return n;
        });
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForObject(anyString(), eq(Long.class))).thenReturn(5L);
        return new ReportService(repo, jdbc);
    }

    @Test
    void generatingReportTwiceChangesNothingTheSecondTime() {
        ReportService service = serviceWithFakeRepo();
        LocalDate day = LocalDate.of(2026, 1, 10);
        assertTrue(service.generate(day, "DAILY"));
        assertFalse(service.generate(day, "DAILY"));
        assertEquals(1, storedKeys.size());
    }

    @Test
    void cleanupTwiceDeletesNothingTheSecondTime() {
        ReportService service = serviceWithFakeRepo();
        service.generate(LocalDate.of(2026, 1, 1), "DAILY");
        service.generate(LocalDate.of(2026, 3, 1), "DAILY");
        LocalDate today = LocalDate.of(2026, 3, 10);
        assertEquals(1, service.deleteOlderThan(30, today));
        assertEquals(0, service.deleteOlderThan(30, today));
        assertEquals(1, storedDates.size());
    }
}
