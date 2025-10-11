package com.pjatk.musiclab.application.port.in;

import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.UpdateArtistCommand;
import com.pjatk.musiclab.domain.exception.UpdateArtistResponse;

public interface IHandleUpdate {
    public UpdateArtistResponse update(String id, UpdateArtistCommand c);
}
