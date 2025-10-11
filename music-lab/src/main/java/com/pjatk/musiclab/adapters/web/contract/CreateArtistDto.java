package com.pjatk.musiclab.adapters.web.contract;

import com.pjatk.musiclab.domain.CreateArtistCommand;

public record CreateArtistDto(String name) {
    public    CreateArtistCommand toCommand() {
        return new CreateArtistCommand(name);
    }
}
