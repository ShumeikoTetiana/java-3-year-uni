package com.gallery.report.job;

import com.gallery.report.repository.ActivityEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivitySummaryTask {

    private final ActivityEventRepository repository;

    @Value("${server.port}")
    private String port;

    @Scheduled(fixedDelayString = "${gallery.scheduler.summary-interval-ms}")
    @SchedulerLock(name = "activitySummary",
            lockAtMostFor = "${gallery.scheduler.lock-at-most-for}",
            lockAtLeastFor = "${gallery.scheduler.lock-at-least-for}")
    public void summarize() {
        log.info("[ShedLock] activitySummary executed on instance :{}, events in DB: {}", port, repository.count());
    }
}
