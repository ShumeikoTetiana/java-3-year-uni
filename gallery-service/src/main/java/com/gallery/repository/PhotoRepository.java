package com.gallery.repository;

import com.gallery.model.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    List<Photo> findByOwner(String owner);

    List<Photo> findByAlbumIdOrderById(Long albumId);
}
