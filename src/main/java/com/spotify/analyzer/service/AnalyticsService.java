package com.spotify.analyzer.service;

import com.spotify.analyzer.domain.Track;
import com.spotify.analyzer.dto.AlbumReportDTO;
import com.spotify.analyzer.repository.TrackRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnalyticsService {

    private final TrackRepository trackRepository;

    public AnalyticsService(TrackRepository trackRepository) {
        this.trackRepository = trackRepository;
    }

    public AlbumReportDTO getAlbumReport(String albumName, String albumId) {
        List<Track> tracks = trackRepository.findByAlbumId(albumId);

        if (tracks.isEmpty()) {
            return null;
        }

        long totalDurationMs = tracks.stream().mapToLong(Track::getDurationMs).sum();
        long explicitCount = tracks.stream().filter(Track::getExplicit).count();

        return AlbumReportDTO.builder()
                .albumName(albumName)
                .totalTracks(tracks.size())
                .totalDurationMinutes(totalDurationMs / 60000)
                .explicitTracksCount(explicitCount)
                .build();
    }
}