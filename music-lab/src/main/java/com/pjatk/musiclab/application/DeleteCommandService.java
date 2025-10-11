package com.pjatk.musiclab.application;

import com.pjatk.musiclab.application.port.in.IHandleDelete;
import com.pjatk.musiclab.application.port.out.ArtistDeletePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteCommandService implements IHandleDelete {

    private final ArtistDeletePort deletePort;

    @Override
    public void delete(String id) {
        System.out.println(id);
        if (id.isBlank() || id==null) throw new IllegalArgumentException("ID is required");
        deletePort.delete(id);
    }
}
