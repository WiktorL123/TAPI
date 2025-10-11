package com.pjatk.musiclab.adapters.web.contract;

import com.pjatk.musiclab.domain.exception.UpdateArtistResponse;

public record UpdateArtistResponseDto(String name, String id) {
    public static UpdateArtistResponseDto from(UpdateArtistResponse artistResponse){
        return new UpdateArtistResponseDto(artistResponse.name(), artistResponse.id());
    }
}
