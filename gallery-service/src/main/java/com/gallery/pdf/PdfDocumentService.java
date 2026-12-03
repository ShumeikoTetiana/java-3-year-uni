package com.gallery.pdf;

import com.gallery.exception.ReportTooLargeException;
import com.gallery.model.AccessLevel;
import com.gallery.model.Album;
import com.gallery.model.Photo;
import com.gallery.model.Tag;
import com.gallery.repository.PhotoRepository;
import com.gallery.service.AlbumService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PdfDocumentService {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final PdfRenderer renderer;
    private final AlbumService albumService;
    private final PhotoRepository photoRepository;
    private final ZoneId zone;
    private final int maxRows;

    public PdfDocumentService(PdfRenderer renderer, AlbumService albumService, PhotoRepository photoRepository,
                              @Value("${gallery.report.zone}") String zone,
                              @Value("${gallery.report.max-rows}") int maxRows) {
        this.renderer = renderer;
        this.albumService = albumService;
        this.photoRepository = photoRepository;
        this.zone = ZoneId.of(zone);
        this.maxRows = maxRows;
    }

    public byte[] albumCard(Long albumId, String owner) {
        Album album = albumService.getOwnedEntity(albumId, owner);
        List<Photo> photos = photoRepository.findByAlbumIdOrderById(albumId);
        return renderer.render("pdf/album-card.ftlh", new AlbumCardData(album.getName(), album.getOwner(), now(),
                rows(photos), photos.size(), count(photos, AccessLevel.PUBLIC),
                count(photos, AccessLevel.SHARED), count(photos, AccessLevel.PRIVATE)));
    }

    public byte[] photosReport() {
        long total = photoRepository.count();
        if (total > maxRows) {
            throw new ReportTooLargeException("Report has " + total + " rows, the limit is " + maxRows
                    + ". Narrow the selection or increase gallery.report.max-rows");
        }
        List<Photo> photos = photoRepository.findAll(Sort.by("id"));
        return renderer.render("pdf/photos-report.ftlh",
                new PhotosReportData("Звіт: усі фотографії", now(), rows(photos), photos.size()));
    }

    public byte[] albumCertificate(Long albumId, String owner) {
        Album album = albumService.getOwnedEntity(albumId, owner);
        List<Photo> photos = photoRepository.findByAlbumIdOrderById(albumId);
        return renderer.render("pdf/album-certificate.ftlh", new AlbumCertificateData(
                "A-" + album.getId() + "-" + System.currentTimeMillis(), album.getName(), album.getOwner(),
                format(album.getCreatedAt()), now(), photos.size(), count(photos, AccessLevel.PUBLIC)));
    }

    private List<PhotoRow> rows(List<Photo> photos) {
        List<PhotoRow> rows = new ArrayList<>();
        for (Photo photo : photos) {
            String tags = photo.getTags().stream().map(Tag::getName).sorted(Comparator.naturalOrder())
                    .reduce((a, b) -> a + ", " + b).orElse("-");
            rows.add(new PhotoRow(rows.size() + 1, photo.getTitle(), photo.getOwner(), label(photo.getAccessLevel()),
                    tags, format(photo.getCreatedAt())));
        }
        return rows;
    }

    private int count(List<Photo> photos, AccessLevel level) {
        return (int) photos.stream().filter(p -> p.getAccessLevel() == level).count();
    }

    private String label(AccessLevel level) {
        return switch (level) {
            case PRIVATE -> "Приватне";
            case SHARED -> "Спільне";
            case PUBLIC -> "Публічне";
        };
    }

    private String now() {
        return FORMAT.format(LocalDateTime.now(zone));
    }

    private String format(LocalDateTime value) {
        if (value == null) {
            return "-";
        }
        return FORMAT.format(value.atZone(ZoneId.systemDefault()).withZoneSameInstant(zone));
    }
}
