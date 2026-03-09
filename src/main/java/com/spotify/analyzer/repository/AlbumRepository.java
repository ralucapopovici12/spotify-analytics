package com.spotify.analyzer.repository;

import com.spotify.analyzer.domain.Album;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlbumRepository extends CrudRepository<Album, String> {
    List<Album> findByArtistId(String artistId);
}
