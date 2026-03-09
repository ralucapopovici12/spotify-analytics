package com.spotify.analyzer.controller;

import com.spotify.analyzer.domain.Album;
import com.spotify.analyzer.domain.Artist;
import com.spotify.analyzer.dto.AlbumReportDTO;
import com.spotify.analyzer.repository.AlbumRepository;
import com.spotify.analyzer.repository.ArtistRepository;
import com.spotify.analyzer.repository.TrackRepository;
import com.spotify.analyzer.service.AnalyticsService;
import com.spotify.analyzer.service.SpotifyDataService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/spotify")
public class SpotifyController {

    private final SpotifyDataService dataService;
    private final AnalyticsService analyticsService;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;

    public SpotifyController(SpotifyDataService dataService,
                             AnalyticsService analyticsService,
                             ArtistRepository artistRepository,
                             AlbumRepository albumRepository,
                             TrackRepository trackRepository) {
        this.dataService = dataService;
        this.analyticsService = analyticsService;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.trackRepository = trackRepository;
    }

    /**
     * Triggers a full synchronization for a specific artist.
     * Usage: POST http://localhost:8080/api/spotify/sync?artistName=Eminem
     */
    @PostMapping("/sync")
    public String syncArtist(@RequestParam String artistName) {
        dataService.fetchAndSaveArtist(artistName);

        Artist artist = artistRepository.findByName(artistName);

        if (artist != null) {
            String artistId = artist.getArtistId();

            dataService.fetchAndSaveAlbums(artistId);

            List<Album> artistAlbums = albumRepository.findByArtistId(artistId);
            artistAlbums.forEach(album -> {
                dataService.fetchAndSaveTracks(album.getAlbumId());
            });

            return "Full synchronization completed for: " + artistName;
        }

        return "Artist not found.";
    }
    /**
     * Returns a JSON list of analytical reports for all stored albums.
     * Usage: GET http://localhost:8080/api/spotify/reports
     */
    @GetMapping("/reports")
    public List<AlbumReportDTO> getReports() {
        List<AlbumReportDTO> reports = new ArrayList<>();

        albumRepository.findAll().forEach(album -> {
            AlbumReportDTO report = analyticsService.getAlbumReport(album.getName(), album.getAlbumId());
            if (report != null) {
                reports.add(report);
            }
        });

        return reports;
    }

    /**
     * Search for specific tracks across all albums.
     * Usage: GET http://localhost:8080/api/spotify/tracks/search?name=Starboy
     */
    @GetMapping("/tracks/search")
    public List<com.spotify.analyzer.domain.Track> searchTracks(@RequestParam String name) {
        return trackRepository.searchByName(name);
    }
}