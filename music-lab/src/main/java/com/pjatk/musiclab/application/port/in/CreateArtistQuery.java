package com.pjatk.musiclab.application.port.in;

import com.pjatk.musiclab.domain.Artist;

public interface CreateArtistQuery {
    void createArtist(Artist artist);
}
