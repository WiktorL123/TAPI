package com.pjatk.musiclab.adapters.web.contract;

import com.pjatk.musiclab.domain.CreateArtistCommand;

public record CreateArtistDto(String name) {
    public static CreateArtistDto from(CreateArtistCommand createCommand) {
        return new CreateArtistDto(createCommand.name());}
}
