package com.gallery.report.job;

import com.gallery.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDate;

@DisallowConcurrentExecution
@RequiredArgsConstructor
public class StatsReportJob implements Job {

    public static final String REPORT_TYPE = "reportType";

    private final ReportService reportService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap data = context.getMergedJobDataMap(); // JobDetail + Trigger, тригер важливіший
        String type = data.getString(REPORT_TYPE);
        if (type == null) {
            throw new JobExecutionException("Missing JobDataMap key '" + REPORT_TYPE + "'", false);
        }
        try {
            reportService.generate(LocalDate.now(), type);
        } catch (RuntimeException e) {
            throw new JobExecutionException(e, false);
        }
    }
}
