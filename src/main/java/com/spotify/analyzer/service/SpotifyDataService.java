package com.spotify.analyzer.service;

import com.spotify.analyzer.domain.Album;
import com.spotify.analyzer.domain.Artist;
import com.spotify.analyzer.domain.Track;
import com.spotify.analyzer.repository.AlbumRepository;
import com.spotify.analyzer.repository.ArtistRepository;
import com.spotify.analyzer.repository.TrackRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SpotifyDataService {

    private final SpotifyAuthService authService;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public SpotifyDataService(SpotifyAuthService authService,
                              ArtistRepository artistRepository,
                              AlbumRepository albumRepository,
                              TrackRepository trackRepository) {
        this.authService = authService;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.trackRepository = trackRepository;
    }

    public void fetchAndSaveArtist(String artistName) {
        String token = authService.getAccessToken();
        if (token == null) {
            log.error("Authentication failed: Access token is null");
            return;
        }

        String url = "https://api.spotify.com/v1/search?q=" + artistName + "&type=artist&limit=1";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            Map artistsMap = (Map) response.getBody().get("artists");
            List<Object> items = (List<Object>) artistsMap.get("items");

            if (items != null && !items.isEmpty()) {
                Map<String, Object> artistData = (Map<String, Object>) items.get(0);
                String id = (String) artistData.get("id");

                if (!artistRepository.existsById(id)) {
                    Artist artist = Artist.builder()
                            .artistId(id)
                            .name((String) artistData.get("name"))
                            .popularity((Integer) artistData.getOrDefault("popularity", 0))
                            .followers(0)
                            .genres("[]")
                            .build();
                    artistRepository.save(artist);
                    log.info("Artist saved to database: {}", artist.getName());
                } else {
                    log.info("Artist {} already exists in database", artistData.get("name"));
                }
            }
        } catch (Exception e) {
            log.error("Error fetching artist {}: {}", artistName, e.getMessage());
        }
    }

    public void fetchAndSaveAlbums(String artistId) {
        String token = authService.getAccessToken();
        if (token == null) return;

        String url = "https://api.spotify.com/v1/artists/" + artistId + "/albums";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            List<Map<String, Object>> items = (List<Map<String, Object>>) response.getBody().get("items");

            if (items != null) {
                int newAlbums = 0;
                for (Map<String, Object> albumData : items) {
                    String id = (String) albumData.get("id");
                    if (!albumRepository.existsById(id)) {
                        Album album = Album.builder()
                                .albumId(id)
                                .name((String) albumData.get("name"))
                                .releaseDate(parseSpotifyDate((String) albumData.get("release_date")))
                                .totalTracks((Integer) albumData.get("total_tracks"))
                                .artistId(artistId)
                                .isNew(true)
                                .build();
                        albumRepository.save(album);
                        newAlbums++;
                    }
                }
                log.info("Processed albums for artist {}. New albums saved: {}", artistId, newAlbums);
            }
        } catch (Exception e) {
            log.error("Error fetching albums for artist {}: {}", artistId, e.getMessage());
        }
    }

    public void fetchAndSaveTracks(String albumId) {
        String token = authService.getAccessToken();
        if (token == null) return;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            String url = "https://api.spotify.com/v1/albums/" + albumId + "/tracks";
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("items")) {
                List<Map<String, Object>> items = (List<Map<String, Object>>) response.getBody().get("items");

                int tracksSaved = 0;
                for (Map<String, Object> trackData : items) {
                    String id = (String) trackData.get("id");

                    if (trackRepository.findById(id).isEmpty()) {
                        Track track = Track.builder()
                                .trackId(id)
                                .name((String) trackData.get("name"))
                                .albumId(albumId)
                                .durationMs((Integer) trackData.get("duration_ms"))
                                .explicit((Boolean) trackData.get("explicit"))
                                .isNew(true)
                                .build();

                        trackRepository.save(track);
                        tracksSaved++;
                    }
                }
                log.info("Album {}: {} new tracks saved", albumId, tracksSaved);
            }
        } catch (Exception e) {
            log.error("Error fetching tracks for album {}: {}", albumId, e.getMessage());
        }
    }

    public void updateTracksFeatures() {
        String token = authService.getAccessToken();
        if (token == null) return;

        List<Track> tracksToUpdate = ((List<Track>) trackRepository.findAll())
                .stream()
                .filter(t -> t.getTempo() == null)
                .toList();

        if (tracksToUpdate.isEmpty()) {
            log.info("No tracks require audio features update.");
            return;
        }

        for (int i = 0; i < tracksToUpdate.size(); i += 100) {
            int end = Math.min(i + 100, tracksToUpdate.size());
            List<Track> batch = tracksToUpdate.subList(i, end);
            String ids = String.join(",", batch.stream().map(Track::getTrackId).toList());

            try {
                String url = "https://api.spotify.com/v1/audio-features?ids=" + ids;
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                HttpEntity<String> entity = new HttpEntity<>(headers);

                ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
                List<Map<String, Object>> allFeatures = (List<Map<String, Object>>) response.getBody().get("audio_features");

                if (allFeatures != null) {
                    for (int j = 0; j < batch.size(); j++) {
                        Map<String, Object> features = allFeatures.get(j);
                        if (features == null) continue;

                        Track track = batch.get(j);
                        mapAudioFeatures(track, features);
                        track.setNew(false);
                        trackRepository.save(track);
                    }
                    log.info("Updated audio features for a batch of {} tracks", batch.size());
                }
            } catch (Exception e) {
                log.error("Batch update failed for audio features: {}", e.getMessage());
            }
        }
    }

    private void mapAudioFeatures(Track track, Map<String, Object> features) {
        track.setDanceability(new java.math.BigDecimal(features.get("danceability").toString()));
        track.setEnergy(new java.math.BigDecimal(features.get("energy").toString()));
        track.setTempo(new java.math.BigDecimal(features.get("tempo").toString()));
        track.setValence(new java.math.BigDecimal(features.get("valence").toString()));
        track.setAcousticness(new java.math.BigDecimal(features.get("acousticness").toString()));
        track.setInstrumentalness(new java.math.BigDecimal(features.get("instrumentalness").toString()));
        track.setLiveness(new java.math.BigDecimal(features.get("liveness").toString()));
        track.setSpeechiness(new java.math.BigDecimal(features.get("speechiness").toString()));
        track.setLoudness(new java.math.BigDecimal(features.get("loudness").toString()));
        track.setKey((Integer) features.get("key"));
        track.setMode((Integer) features.get("mode"));
    }

    private LocalDate parseSpotifyDate(String dateStr) {
        try {
            if (dateStr == null || dateStr.isEmpty()) return LocalDate.now();
            if (dateStr.length() == 4) return LocalDate.of(Integer.parseInt(dateStr), 1, 1);
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
}