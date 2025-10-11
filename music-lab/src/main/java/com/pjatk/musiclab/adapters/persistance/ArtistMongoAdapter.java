package com.pjatk.musiclab.adapters.persistance;

import com.pjatk.musiclab.application.port.out.ArtistDeletePort;
import com.pjatk.musiclab.application.port.out.ArtistUpdatePort;
import com.pjatk.musiclab.domain.*;
import com.pjatk.musiclab.domain.exception.NotFoundException;
import com.pjatk.musiclab.domain.exception.UpdateArtistResponse;
import org.springframework.dao.DuplicateKeyException;
import com.pjatk.musiclab.adapters.persistance.repositories.ArtistsRepository;
import com.pjatk.musiclab.application.port.out.ArtistReadPort;
import com.pjatk.musiclab.application.port.out.CreateArtistPort;
import com.pjatk.musiclab.domain.exception.ArtistAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ArtistMongoAdapter implements ArtistReadPort, CreateArtistPort, ArtistDeletePort, ArtistUpdatePort {

    private final ArtistsRepository repo;

    @Override
    public UpdateArtistResponse update(UpdateArtistCommand cmd, String id) {
        var existing = repo.existsById(id);
        if (!existing) throw new NotFoundException("No artist with id" + id + " found");
        var toSave = new MongoArtistDocument();
        toSave.setName(cmd.name());
        var saved = repo.save(toSave);
        return new UpdateArtistResponse(saved.getName(), saved.getId());
    }

    @Override
    public void delete(String id) {
            var doc = repo.existsById(id);
            if (!doc) throw new NotFoundException("No artist with id" + id + " found");
            repo.deleteById(id);
    }

    @Override
    public CreateArtistResponse createArtist(CreateArtistCommand createCommand){
        try{
            var document = new MongoArtistDocument();
            document.setId(null);
            document.setName(createCommand.name());
            var toSave = repo.insert(document);
            return new CreateArtistResponse(toSave.getName(), document.getId());
        }catch (DuplicateKeyException e){
            throw new ArtistAlreadyExistsException("Artist with name " + createCommand.name() + " already exists ");
        }
    }

    @Override
    public List<Artist> findByNamePrefix(String prefix, Pageable pageable) {
        String pattern = (prefix == null || prefix.isBlank())
                ? ".*"
                : "^" + Pattern.quote(prefix);

        return repo.findByNamePrefixRegex(pattern, pageable).stream()
                .map(d -> new Artist(d.getName()))
                .toList();
    }

    @Override
    public List<FlattenedTrack> searchTracks(String q, String genre, Pageable pageable) {
        if ((q == null || q.isBlank()) && (genre == null || genre.isBlank())) {
            return repo.searchAll(pageable).stream()
                    .map(v -> new FlattenedTrack(v.getArtistName(), v.getTrackName(), v.getGenre()))
                    .toList();
        }
        if (q != null && !q.isBlank() && (genre == null || genre.isBlank())) {
            String qRegex = Pattern.quote(q); // tylko fragment, bez '^' – test chce contains
            return repo.searchByQ(qRegex, pageable).stream()
                    .map(v -> new FlattenedTrack(v.getArtistName(), v.getTrackName(), v.getGenre()))
                    .toList();
        }
        if ((q == null || q.isBlank()) && genre != null && !genre.isBlank()) {
            return repo.searchByGenre(genre, pageable).stream()
                    .map(v -> new FlattenedTrack(v.getArtistName(), v.getTrackName(), v.getGenre()))
                    .toList();
        }
        String qRegex = Pattern.quote(q);
        return repo.searchByQAndGenre(qRegex, genre, pageable).stream()
                .map(v -> new FlattenedTrack(v.getArtistName(), v.getTrackName(), v.getGenre()))
                .toList();
    }
}

