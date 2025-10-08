// src/main/java/com/pjatk/musiclab/adapters/web/TracksController.java
package com.pjatk.musiclab.adapters.web;

import com.pjatk.musiclab.adapters.web.contract.TrackSearchDto;
import com.pjatk.musiclab.application.port.in.SearchTracksQuery;
import com.pjatk.musiclab.domain.FlattenedTrack;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tracks")
public class TracksController {

    private final SearchTracksQuery searchTracks;

    @GetMapping("/search")
    public List<TrackSearchDto> search(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "genre", required = false) String genre,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return searchTracks.search(q, genre, PageRequest.of(page, size))
                .stream().map(TrackSearchDto::from).toList();
    }
}

