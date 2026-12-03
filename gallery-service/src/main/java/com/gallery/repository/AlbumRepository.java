package com.gallery.repository;

import com.gallery.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlbumRepository extends JpaRepository<Album, Long> {
    List<Album> findByOwner(String owner);

    Optional<Album> findFirstByOwnerAndNameOrderByIdAsc(String owner, String name);
}
