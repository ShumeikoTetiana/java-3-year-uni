package com.gallery.job;

import com.gallery.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.quartz.*;

import java.time.LocalDate;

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
            throw new JobExecutionException(e, false);}}}