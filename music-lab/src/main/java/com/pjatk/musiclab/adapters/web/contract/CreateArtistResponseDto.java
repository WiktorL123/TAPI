package com.pjatk.musiclab.adapters.web.contract;
import com.pjatk.musiclab.domain.CreateArtistResponse;

public record CreateArtistResponseDto(String name, String id) {
    public static CreateArtistResponseDto from(CreateArtistResponse r){
        return new CreateArtistResponseDto(r.name(), r.id());
    }
}
