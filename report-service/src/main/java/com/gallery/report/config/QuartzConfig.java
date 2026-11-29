package com.gallery.report.config;

import com.gallery.report.job.ReportCleanupJob;
import com.gallery.report.job.StatsReportJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class QuartzConfig {
    public static final String GROUP = "gallery";
    public static final String TIME_ZONE = "Europe/Kyiv";
    public static final JobKey STATS_JOB = JobKey.jobKey("statsReport", GROUP);
    public static final JobKey CLEANUP_JOB = JobKey.jobKey("reportCleanup", GROUP);

    @Bean
    public JobDetail statsReportJobDetail() {
        return JobBuilder.newJob(StatsReportJob.class)
                .withIdentity(STATS_JOB)
                .usingJobData(StatsReportJob.REPORT_TYPE, "DAILY")
                .storeDurably()
                .build();
    }

    @Bean
    public JobDetail reportCleanupJobDetail() {
        return JobBuilder.newJob(ReportCleanupJob.class)
                .withIdentity(CLEANUP_JOB)
                .usingJobData(ReportCleanupJob.RETENTION_DAYS, 30)
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger statsDailyTrigger() {
        return TriggerBuilder.newTrigger()
                .withIdentity("statsDaily", GROUP)
                .forJob(STATS_JOB)
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 23 * * ?")
                        .inTimeZone(TimeZone.getTimeZone(TIME_ZONE))
                        .withMisfireHandlingInstructionFireAndProceed())
                .build();
    }

    @Bean
    public Trigger statsDemoTrigger() {
        return TriggerBuilder.newTrigger()
                .withIdentity("statsDemo", GROUP)
                .forJob(STATS_JOB)
                .usingJobData(StatsReportJob.REPORT_TYPE, "DEMO")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInMinutes(1)
                        .repeatForever()
                        .withMisfireHandlingInstructionNextWithExistingCount())
                .build();
    }

    @Bean
    public Trigger reportCleanupTrigger(@Value("${gallery.quartz.cleanup-cron:0 0 3 * * ?}") String cron) {
        return TriggerBuilder.newTrigger()
                .withIdentity("reportCleanup", GROUP)
                .forJob(CLEANUP_JOB)
                .withSchedule(CronScheduleBuilder.cronSchedule(cron)
                        .inTimeZone(TimeZone.getTimeZone(TIME_ZONE))
                        .withMisfireHandlingInstructionDoNothing())
                .build();
    }
}
