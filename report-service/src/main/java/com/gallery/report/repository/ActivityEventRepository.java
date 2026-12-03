package com.gallery.report.repository;

import com.gallery.report.model.ActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ActivityEventRepository extends JpaRepository<ActivityEvent, UUID> {
    List<ActivityEvent> findAllByOrderByOccurredAtDesc();

    long countByOwner(String owner);

    List<ActivityEvent> findByOwnerOrderByOccurredAtDesc(String owner, Pageable pageable);
}
