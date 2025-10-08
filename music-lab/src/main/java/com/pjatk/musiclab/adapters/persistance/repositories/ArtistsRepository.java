package com.pjatk.musiclab.adapters.persistance.repositories;

import com.pjatk.musiclab.adapters.persistance.MongoArtistDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ArtistsRepository extends MongoRepository<MongoArtistDocument, String> {

    // /artists
    @Query(value = "{ 'Name': { $regex: ?0, $options: 'i' } }")
    List<MongoArtistDocument> findByNamePrefixRegex(String anchoredPrefixRegex, Pageable pageable);

    // /tracks/search – 4 wersje dla opcjonalnych filtrów:

    // 0) bez filtrów
    @Aggregation(pipeline = {
            "{ $unwind: '$albums' }",
            "{ $unwind: '$albums.tracks' }",
            "{ $project: { _id: 0, artistName: '$Name', trackName: '$albums.tracks.name', genre: '$albums.tracks.genre' } }"
    })
    List<TrackView> searchAll(Pageable pageable);

    // 1) tylko q
    @Aggregation(pipeline = {
            "{ $unwind: '$albums' }",
            "{ $unwind: '$albums.tracks' }",
            "{ $match: { 'albums.tracks.name': { $regex: ?0, $options: 'i' } } }",
            "{ $project: { _id: 0, artistName: '$Name', trackName: '$albums.tracks.name', genre: '$albums.tracks.genre' } }"
    })
    List<TrackView> searchByQ(String qRegex, Pageable pageable);

    // 2) tylko genre
    @Aggregation(pipeline = {
            "{ $unwind: '$albums' }",
            "{ $unwind: '$albums.tracks' }",
            "{ $match: { 'albums.tracks.genre': ?0 } }",
            "{ $project: { _id: 0, artistName: '$Name', trackName: '$albums.tracks.name', genre: '$albums.tracks.genre' } }"
    })
    List<TrackView> searchByGenre(String genre, Pageable pageable);

    // 3) q + genre
    @Aggregation(pipeline = {
            "{ $unwind: '$albums' }",
            "{ $unwind: '$albums.tracks' }",
            "{ $match: { 'albums.tracks.name': { $regex: ?0, $options: 'i' }, 'albums.tracks.genre': ?1 } }",
            "{ $project: { _id: 0, artistName: '$Name', trackName: '$albums.tracks.name', genre: '$albums.tracks.genre' } }"
    })
    List<TrackView> searchByQAndGenre(String qRegex, String genre, Pageable pageable);
}

