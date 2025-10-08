// src/main/java/com/pjatk/musiclab/application/port/in/SearchTracksQuery.java
package com.pjatk.musiclab.application.port.in;

import com.pjatk.musiclab.domain.FlattenedTrack;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SearchTracksQuery {
    List<FlattenedTrack> search(String q, String genre, Pageable pageable);
}

