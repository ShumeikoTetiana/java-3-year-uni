package com.gallery.report.listener;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.report.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GalleryEventListener {

    private final ActivityService activityService;

    @RabbitListener(queues = GalleryEvent.QUEUE)
    public void handle(GalleryEvent event) {
        activityService.record(event);
    }
}
