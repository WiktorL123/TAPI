package com.pjatk.musiclab.adapters.web.contract;


import com.pjatk.musiclab.domain.Artist;

public record ArtistDto(String name) {
    public static ArtistDto from(Artist a) { return new ArtistDto(a.name()); }
}
