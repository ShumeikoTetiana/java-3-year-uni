package com.gallery.report.job;

import com.gallery.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDate;

/** ЛР6: нічне очищення старих звітів. */
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class ReportCleanupJob implements Job {

    public static final String RETENTION_DAYS = "retentionDays";

    private final ReportService reportService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap data = context.getMergedJobDataMap();
        if (!data.containsKey(RETENTION_DAYS)) {
            throw new JobExecutionException("Missing JobDataMap key '" + RETENTION_DAYS + "'", false);
        }
        try {
            reportService.deleteOlderThan(data.getInt(RETENTION_DAYS), LocalDate.now());
        } catch (RuntimeException e) {
            throw new JobExecutionException(e, false); // фіксуємо помилку, чекаємо наступного запуску
        }
    }
}
