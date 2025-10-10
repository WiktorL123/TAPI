package com.pjatk.musiclab.application.port.out;

import com.pjatk.musiclab.domain.Artist;
import com.pjatk.musiclab.domain.FlattenedTrack;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ArtistReadPort {
    List<Artist> findByNamePrefix(String prefix, Pageable pageable);
    List<FlattenedTrack> searchTracks(String q, String genre, Pageable pageable);
    void createArtist(Artist artist);
}

