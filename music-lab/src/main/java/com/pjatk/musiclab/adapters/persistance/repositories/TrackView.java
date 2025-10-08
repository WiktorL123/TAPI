package com.pjatk.musiclab.adapters.persistance.repositories;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrackView {
    private String artistName;
    private String trackName;
    private String genre;
}