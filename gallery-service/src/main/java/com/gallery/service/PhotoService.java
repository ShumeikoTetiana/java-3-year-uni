package com.gallery.service;

import com.gallery.annotation.AuditTrail;
import com.gallery.common.dto.GalleryEvent;
import com.gallery.annotation.RateLimited;
import com.gallery.annotation.Retry;
import com.gallery.dto.PhotoRequest;
import com.gallery.dto.PhotoResponse;
import com.gallery.exception.NotFoundException;
import com.gallery.mapper.PhotoMapper;
import com.gallery.model.Photo;
import com.gallery.model.Tag;
import com.gallery.repository.PhotoRepository;
import com.gallery.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PhotoService {
    private final PhotoRepository photoRepository;
    private final TagRepository tagRepository;
    private final AlbumService albumService;
    private final PhotoMapper photoMapper;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher events;

    @AuditTrail("photo.create")
    @RateLimited(maxCalls = 5, perSeconds = 60)
    @Retry(maxAttempts = 3)
    public PhotoResponse create(PhotoRequest request, String owner) {
        Photo photo = photoMapper.toEntity(request);
        photo.setOwner(owner);
        linkAlbumAndTags(photo, request, owner);
        PhotoResponse response = photoMapper.toResponse(photoRepository.save(photo));
        try {
            notificationService.notifyPhotoUploaded(owner, response.title());
        } catch (TaskRejectedException e) {
            log.warn("Notification skipped, async pool is full");
        }
        events.publishEvent(GalleryEvent.of(GalleryEvent.PHOTO_CREATED, owner, response.title()));
        return response;
    }

    @Transactional(readOnly = true)
    public List<PhotoResponse> getAll(String owner) {
        return photoRepository.findByOwner(owner).stream().map(photoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PhotoResponse getById(Long id, String owner) {
        return photoMapper.toResponse(getOwnedEntity(id, owner));
    }

    @AuditTrail("photo.update")
    public PhotoResponse update(Long id, PhotoRequest request, String owner) {
        Photo photo = getOwnedEntity(id, owner);
        photoMapper.update(request, photo);
        linkAlbumAndTags(photo, request, owner);
        return photoMapper.toResponse(photoRepository.save(photo));
    }

    @AuditTrail("photo.delete")
    public void delete(Long id, String owner) {
        Photo photo = getOwnedEntity(id, owner);
        photoRepository.delete(photo);
        events.publishEvent(GalleryEvent.of(GalleryEvent.PHOTO_DELETED, owner, photo.getTitle()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<PhotoResponse> getAllForAdmin() {
        return photoRepository.findAll().stream().map(photoMapper::toResponse).toList();
    }

    private Photo getOwnedEntity(Long id, String owner) {
        return photoRepository.findById(id)
                .filter(photo -> photo.getOwner().equals(owner))
                .orElseThrow(() -> new NotFoundException("Photo not found: " + id));
    }

    private void linkAlbumAndTags(Photo photo, PhotoRequest request, String owner) {
        photo.setAlbum(request.albumId() == null ? null : albumService.getOwnedEntity(request.albumId(), owner));
        photo.setTags(resolveTags(request.tagIds()));
    }

    private Set<Tag> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Tag> found = tagRepository.findAllById(tagIds);
        if (found.size() != tagIds.size()) {
            throw new NotFoundException("Some tags were not found: " + tagIds);
        }
        return new HashSet<>(found);
    }
}
