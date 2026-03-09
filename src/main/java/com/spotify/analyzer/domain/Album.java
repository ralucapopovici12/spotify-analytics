package com.spotify.analyzer.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("albums")
public class Album implements Persistable<String> {

    @Id
    private String albumId;
    private String name;
    private LocalDate releaseDate;
    private Integer totalTracks;
    private String artistId;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public String getId() {
        return albumId;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}