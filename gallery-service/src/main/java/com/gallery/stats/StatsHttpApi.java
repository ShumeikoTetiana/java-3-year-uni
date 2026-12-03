package com.gallery.stats;

import com.gallery.common.dto.GalleryEvent;
import com.gallery.common.dto.ReportDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange("/api")
public interface StatsHttpApi {

    @GetExchange("/reports/{date}/{type}")
    ReportDto report(@PathVariable("date") String date, @PathVariable("type") String type);

    @GetExchange("/activity/count")
    Long count(@RequestParam("owner") String owner);

    @GetExchange("/activity/latest")
    List<GalleryEvent> latest(@RequestParam("owner") String owner, @RequestParam("limit") int limit);
}
