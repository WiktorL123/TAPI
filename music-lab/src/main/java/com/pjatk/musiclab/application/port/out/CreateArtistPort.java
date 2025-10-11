package com.pjatk.musiclab.application.port.out;

import com.pjatk.musiclab.adapters.persistance.MongoArtistDocument;
import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.CreateArtistResponse;

public interface CreateArtistPort {
   CreateArtistResponse createArtist(CreateArtistCommand a);
}
