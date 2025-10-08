package com.pjatk.musiclab.adapters.web;

import com.pjatk.musiclab.adapters.web.contract.ArtistDto;
import com.pjatk.musiclab.application.port.in.ListArtistsQuery;
import com.pjatk.musiclab.domain.Artist;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/artists")
public class ArtistsController {

    private final ListArtistsQuery listArtists;

    @GetMapping
    public List<ArtistDto> list(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return listArtists.listByNamePrefix(name, PageRequest.of(page, size))
                .stream().map(ArtistDto::from).toList();
    }
}
