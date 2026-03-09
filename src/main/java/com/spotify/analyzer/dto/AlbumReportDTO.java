package com.spotify.analyzer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlbumReportDTO {
    private String albumName;
    private int totalTracks;
    private long totalDurationMinutes;
    private long explicitTracksCount;
}