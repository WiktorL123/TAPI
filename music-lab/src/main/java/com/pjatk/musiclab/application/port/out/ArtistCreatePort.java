package com.pjatk.musiclab.application.port.out;

import com.pjatk.musiclab.domain.Artist;

public interface ArtistCreatePort {
    void createArtist(Artist artist);
}
