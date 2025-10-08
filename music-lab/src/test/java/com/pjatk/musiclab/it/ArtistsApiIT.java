package com.pjatk.musiclab.it;

import io.restassured.RestAssured;
import org.hamcrest.Matchers;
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

/**
 * Testy integracyjne dla endpointu {@code /artists}.
 *
 * <p>Testy weryfikują, czy API poprawnie obsługuje:
 * <ul>
 *   <li>paginację wyników artystów,</li>
 *   <li>filtrowanie po prefiksie nazwy artysty (bez rozróżniania wielkości liter),</li>
 *   <li>zwracanie podstawowych informacji o artyście (np. id, name).</li>
 * </ul>
 *
 * <p>W testach wykorzystywany jest tymczasowy serwer MongoDB uruchamiany przez Testcontainers.
 * Baza jest za każdym razem zasiewana przykładowymi danymi, co zapewnia powtarzalność testów.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Testcontainers
class ArtistsApiIT {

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
     *   <li>AC/DC z jednym albumem i jednym utworem,</li>
     *   <li>Aerosmith (bez albumów),</li>
     *   <li>Daft Punk (bez albumów).</li>
     * </ul>
     * Dzięki temu testy są niezależne od danych z zewnątrz.
     */

    @BeforeEach
    void seed() {
        // Czyścimy bazę testową
        mongoTemplate.getDb().drop();

        // Kolekcja docelowa
        var col = mongoTemplate.getDb().getCollection("artists");

        // AC/DC z jednym albumem i jednym utworem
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
                                                .append("media_type", "MPEG")
                                ))
                ));

        var aerosmith = new org.bson.Document()
                .append("Name", "Aerosmith")
                .append("albums", java.util.List.of());

        var daftPunk = new org.bson.Document()
                .append("Name", "Daft Punk")
                .append("albums", java.util.List.of());

        col.insertMany(java.util.List.of(acdc, aerosmith, daftPunk));
    }


    /**
     * Sprawdza, czy endpoint {@code GET /artists}:
     * <ul>
     *   <li>zwraca kod odpowiedzi 200 OK,</li>
     *   <li>uwzględnia parametry paginacji ({@code page}, {@code size}),</li>
     *   <li>filtruje artystów po prefiksie nazwy podanym w parametrze {@code name},</li>
     *   <li>zwraca obiekty z poprawnym polem {@code name}.</li>
     * </ul>
     */
    @Test
    void should_list_artists_with_pagination_and_filter() {
        RestAssured.given()
                .get("http://localhost:8080/artists?name=a&page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(2))
                .body("[0].name", Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")));
    }
}
