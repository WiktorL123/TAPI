package com.pjatk.musiclab.application.port.in;


import com.pjatk.musiclab.domain.Artist;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ListArtistsQuery {
    List<Artist> listByNamePrefix(String prefix, Pageable pageable);
}

