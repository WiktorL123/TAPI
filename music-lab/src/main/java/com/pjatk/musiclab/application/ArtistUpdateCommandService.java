package com.pjatk.musiclab.application;

import com.pjatk.musiclab.application.port.in.IHandleUpdate;
import com.pjatk.musiclab.application.port.out.ArtistUpdatePort;
import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.UpdateArtistCommand;
import com.pjatk.musiclab.domain.exception.UpdateArtistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ArtistUpdateCommandService  implements IHandleUpdate {
    private final ArtistUpdatePort port;
    @Override
    public UpdateArtistResponse update(String id, UpdateArtistCommand c) {
            return port.update(c, id);
    }
}
