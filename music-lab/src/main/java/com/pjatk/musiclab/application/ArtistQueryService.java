package com.pjatk.musiclab.application;

import com.pjatk.musiclab.application.port.in.CreateArtistQuery;
import com.pjatk.musiclab.application.port.in.ListArtistsQuery;
import com.pjatk.musiclab.application.port.in.SearchTracksQuery;
import com.pjatk.musiclab.application.port.out.ArtistReadPort;
import com.pjatk.musiclab.domain.Artist;
import com.pjatk.musiclab.domain.CreateArtistCommand;
import com.pjatk.musiclab.domain.FlattenedTrack;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistQueryService implements ListArtistsQuery, SearchTracksQuery, CreateArtistQuery {

    private final ArtistReadPort readPort;

    @Override
    public List<Artist> listByNamePrefix(String prefix, Pageable pageable) {
        return readPort.findByNamePrefix(prefix, pageable);
    }

    @Override
    public List<FlattenedTrack> search(String q, String genre, Pageable pageable) {
        return readPort.searchTracks(q, genre, pageable);
    }

    @Override
    public void createArtist(Artist artist) {
        return; readPort.createArtist(CreateArtistCommand c);
    }
}
