package com.spotify.analyzer.repository;

import com.spotify.analyzer.domain.Artist;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistRepository extends CrudRepository<Artist, String> {
    Artist findByName(String name);

    @Query("SELECT * FROM artists WHERE genres LIKE %:genre%")
    List<Artist> findByGenre(@Param("genre") String genre);

    @Query("SELECT * FROM artists ORDER BY popularity DESC LIMIT 10")
    List<Artist> findTop10ByPopularity();
}