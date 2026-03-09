package com.spotify.analyzer.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("artists")
public class Artist implements Persistable<String> {

    @Id
    private String artistId;
    private String name;
    private Integer popularity;
    private Integer followers;
    private String genres;

    @Override
    public String getId() {
        return artistId;
    }

    @Override
    @Transient
    public boolean isNew() {
        return true;
    }
}