package com.pjatk.musiclab.application.port.out;

import com.pjatk.musiclab.domain.UpdateArtistCommand;
import com.pjatk.musiclab.domain.exception.UpdateArtistResponse;

public interface ArtistUpdatePort {
    UpdateArtistResponse update(UpdateArtistCommand cmd, String id);
}
