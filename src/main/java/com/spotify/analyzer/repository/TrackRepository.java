package com.spotify.analyzer.repository;

import com.spotify.analyzer.domain.Track;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackRepository extends CrudRepository<Track, String> {
    List<Track> findByAlbumId(String albumId);

    @Query("SELECT * FROM tracks WHERE LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Track> searchByName(String name);

    void deleteByAlbumId(String albumId);
}