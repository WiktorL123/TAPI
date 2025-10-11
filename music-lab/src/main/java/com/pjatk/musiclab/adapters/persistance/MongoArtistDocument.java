// src/main/java/com/pjatk/musiclab/adapters/persistance/MongoArtistDocument.java
package com.pjatk.musiclab.adapters.persistance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("artists")
public class MongoArtistDocument {
    @Id
    private String id;
    @Indexed(unique = true)
    private String Name;
    private List<Album> albums;

    public record Album(Integer source_id, String title, List<Track> tracks) {}
    public record Track(Integer source_id, String name, String composer,
                        Integer milliseconds, Integer bytes, Double unit_price,
                        String genre, String media_type) {}
}


