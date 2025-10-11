package com.pjatk.musiclab.application.port.in;

import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.CreateArtistResponse;

public interface IHandleCreateArtist {
    CreateArtistResponse createArtist(CreateArtistCommand a);
}
