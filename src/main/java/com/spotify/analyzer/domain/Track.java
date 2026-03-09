package com.spotify.analyzer.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("tracks")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Track implements Persistable<String> {

    @Id
    @Column("track_id")
    private String trackId;

    @Column("name")
    private String name;

    @Column("album_id")
    private String albumId;

    @Column("duration_ms")
    private Integer durationMs;

    @Column("explicit")
    private Boolean explicit;

    @Column("popularity")
    private Integer popularity;

    @Column("danceability")
    private BigDecimal danceability;

    @Column("energy")
    private BigDecimal energy;

    @Column("key") // Recomandat în query-uri ca "key"
    private Integer key;

    @Column("loudness")
    private BigDecimal loudness;

    @Column("mode")
    private Integer mode;

    @Column("speechiness")
    private BigDecimal speechiness;

    @Column("acousticness")
    private BigDecimal acousticness;

    @Column("instrumentalness")
    private BigDecimal instrumentalness;

    @Column("liveness")
    private BigDecimal liveness;

    @Column("valence")
    private BigDecimal valence;

    @Column("tempo")
    private BigDecimal tempo;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public String getId() {
        return trackId;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}