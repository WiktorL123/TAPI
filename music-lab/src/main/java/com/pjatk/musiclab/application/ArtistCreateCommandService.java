package com.pjatk.musiclab.application;

import com.pjatk.musiclab.application.port.in.IHandleCreateArtist;
import com.pjatk.musiclab.application.port.out.CreateArtistPort;
import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.CreateArtistResponse;
import com.pjatk.musiclab.domain.exception.NameNotProvidedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class ArtistCreateCommandService implements IHandleCreateArtist {

    private final CreateArtistPort port;

    @Override
    public CreateArtistResponse createArtist(CreateArtistCommand a){
        if (a == null || a.name() == null || a.name().isBlank())  throw new NameNotProvidedException("Name cannot be blank");
     return port.createArtist(a);
    }
}
