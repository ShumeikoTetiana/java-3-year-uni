package com.gallery.report.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ShedLockTest {

    @Test
    void scheduledMethodIsLocked() throws NoSuchMethodException {
        Method method = ActivitySummaryTask.class.getMethod("summarize");

        assertNotNull(method.getAnnotation(Scheduled.class));
        assertEquals("activitySummary", method.getAnnotation(SchedulerLock.class).name());
    }
}
