package com.pjatk.musiclab.adapters.web.contract;

import com.pjatk.musiclab.domain.UpdateArtistCommand;

public record UpdateArtistDto(String name) {
    public UpdateArtistCommand toCommand(String name) {
        return new UpdateArtistCommand(name);
    }
}
