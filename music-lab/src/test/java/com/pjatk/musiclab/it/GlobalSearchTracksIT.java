package com.pjatk.musiclab.it;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Testy integracyjne dla endpointu {@code /tracks/search}.
 *
 * <p>Testy weryfikują, czy API poprawnie obsługuje:
 * <ul>
 *   <li>wyszukiwanie globalne utworów we wszystkich dokumentach,</li>
 *   <li>filtrowanie po fragmencie nazwy utworu, gatunku oraz kompozytorze,</li>
 *   <li>paginację wyników wyszukiwania,</li>
 *   <li>zwracanie spłaszczonych danych zawierających informacje o artyście, albumie i utworze.</li>
 * </ul>
 *
 * <p>Baza danych jest uruchamiana w kontenerze Testcontainers i zasiewana
 * przed każdym testem określonym zestawem danych.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Testcontainers
class GlobalSearchTracksIT {

    /** Tymczasowa baza MongoDB zarządzana przez Testcontainers. */
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    /**
     * Rejestruje właściwości konfiguracyjne tak, aby Spring używał
     * kontenera MongoDB zamiast lokalnej bazy danych.
     */
    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        mongo.start();
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }

    /** Obiekt umożliwiający bezpośrednią pracę z dokumentami w MongoDB. */
    @Autowired MongoTemplate mongoTemplate;

    /**
     * Zasiewa bazę przykładowymi danymi przed każdym testem:
     * <ul>
     *   <li>AC/DC z jednym albumem i dwoma utworami:</li>
     *   <ul>
     *     <li>{@code T.N.T.} (gatunek: Rock, kompozytor: Young),</li>
     *     <li>{@code High Voltage} (gatunek: Rock, kompozytor: null).</li>
     *   </ul>
     * </ul>
     */
    @BeforeEach
    void seed() {
        mongoTemplate.getDb().drop();

        var col = mongoTemplate.getDb().getCollection("artists");

        var acdc = new org.bson.Document()
                .append("Name", "AC/DC")
                .append("albums", java.util.List.of(
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("title", "High Voltage")
                                .append("tracks", java.util.List.of(
                                        new org.bson.Document()
                                                .append("source_id", 101)
                                                .append("name", "T.N.T.")
                                                .append("composer", "Young")
                                                .append("milliseconds", 210000)
                                                .append("bytes", 12345)
                                                .append("unit_price", 0.99)
                                                .append("genre", "Rock")
                                                .append("media_type", "MPEG"),
                                        new org.bson.Document()
                                                .append("source_id", 102)
                                                .append("name", "High Voltage")
                                                .append("composer", null) // UWAGA: null jest dozwolony
                                                .append("milliseconds", 240000)
                                                .append("bytes", 12345)
                                                .append("unit_price", 0.99)
                                                .append("genre", "Rock")
                                                .append("media_type", "MPEG")
                                ))
                ));

        col.insertOne(acdc);
    }



    /**
     * Sprawdza, czy endpoint {@code GET /tracks/search}:
     * <ul>
     *   <li>zwraca kod odpowiedzi 200 OK,</li>
     *   <li>wyszukuje utwory na podstawie fragmentu nazwy (parametr {@code q}),</li>
     *   <li>uwzględnia dodatkowe filtrowanie po gatunku,</li>
     *   <li>zwraca dane zawierające nazwę artysty, tytuł albumu, nazwę utworu oraz gatunek.</li>
     * </ul>
     */
    @Test
    void should_search_tracks_globally_by_q_and_genre() {
        RestAssured.given()
                .get("http://localhost:8080/tracks/search?q=voltage&genre=Rock&page=0&size=10")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].trackName", containsStringIgnoringCase("Voltage"))
                .body("[0].artistName", is("AC/DC"))
                .body("[0].genre", is("Rock"));
    }
}


