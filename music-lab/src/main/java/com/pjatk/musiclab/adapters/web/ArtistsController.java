package com.pjatk.musiclab.adapters.web;

import com.pjatk.musiclab.adapters.web.contract.ArtistDto;
import com.pjatk.musiclab.adapters.web.contract.CreateArtistDto;
import com.pjatk.musiclab.adapters.web.contract.CreateArtistResponseDto;
import com.pjatk.musiclab.application.port.in.IHandleCreateArtist;
import com.pjatk.musiclab.application.port.in.IHandleDelete;
import com.pjatk.musiclab.application.port.in.ListArtistsQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/artists")
public class ArtistsController {

    private final ListArtistsQuery listArtists;
    private final IHandleCreateArtist createArtist;
    private final IHandleDelete deleteArtist;


    @GetMapping
    public List<ArtistDto> list(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return listArtists.listByNamePrefix(name, PageRequest.of(page, size))
                .stream().map(ArtistDto::from).toList();
                        //.map(dto =>from(dto)
    }

    @PostMapping
    public ResponseEntity<CreateArtistResponseDto> create(@RequestBody CreateArtistDto dto) {
        var response = createArtist.createArtist(dto.toCommand());
        var location = java.net.URI.create("/artists/" + response.id());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .location(location)
                .body(CreateArtistResponseDto.from(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id){
            deleteArtist.delete(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
