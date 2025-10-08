package com.pjatk.musiclab.adapters.web.contract;

import com.pjatk.musiclab.domain.FlattenedTrack;

public record TrackSearchDto(String artistName, String trackName, String genre) {
    public static TrackSearchDto from(FlattenedTrack t) {
        return new TrackSearchDto(t.artistName(), t.trackName(), t.genre());
    }
}
