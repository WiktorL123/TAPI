package com.pjatk.musiclab.it;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * <h1>ArtistsMutationsIT</h1>
 *
 * <p>Integracyjne testy mutujące (create / delete / update) dla zasobu <code>/artists</code>.
 * Testy uruchamiają tymczasową bazę MongoDB w kontenerze (Testcontainers),
 * zasiewają środowisko testowe i komunikują się z aplikacją przez HTTP
 * (RestAssured), weryfikując kontrakt API.\
 * Te testy są zaprojektowane jako <strong>zadanie dla studentów</strong> —
 * implementacja aplikacji ma spełnić poniższe wymagania.</p>
 *
 * <h2>Założenia API (kontrakt do spełnienia)</h2>
 * <ul>
 *   <li><b>POST /artists</b> — tworzy nowego artystę.</li>
 *   <ul>
 *     <li>Body (JSON): <code>{ "name": "Queen", "albums": [] }</code> ("albums" opcjonalne).</li>
 *     <li>Odpowiedź: <b>201 Created</b> + nagłówek <b>Location</b> z adresem <code>/artists/{id}</code>.</li>
 *     <li>Warstwa REST posługuje się kluczem <code>name</code>, podczas gdy w Mongo dokument ma pole <code>Name</code> (duże N).</li>
 *   </ul>
 *   <li><b>DELETE /artists/{id}</b> — usuwa artystę po identyfikatorze, zwraca <b>204 No Content</b>.</li>
 *   <li><b>PUT /artists/{id}</b> — (opcjonalnie) pełna aktualizacja nazwy/artysty; zwraca <b>200 OK</b> i zaktualizowany JSON.</li>
 *   <li><b>GET /artists</b> — już istniejący endpoint: filtruje po prefiksie <code>name</code> oraz wspiera paginację (<code>page</code>, <code>size</code>).</li>
 * </ul>
 *
 * <h2>Wskazówki implementacyjne</h2>
 * <ul>
 *   <li>Zachowaj architekturę heksagonalną: dodaj port(y) wyjściowe do zapisu/usunięcia/aktualizacji i adapter MongoDB.</li>
 *   <li>Walidacja minimalna: <code>name</code> nie powinno być puste/null — sugerowany <b>400 Bad Request</b> (testy poniżej nie wymuszają walidacji błędów, ale jest to mile widziane).</li>
 *   <li>Generowanie <code>id</code> może pozostać po stronie MongoDB.</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Testcontainers
public class ArtistsMutationsIT {

    /** Tymczasowa baza MongoDB zarządzana przez Testcontainers. */
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    /** Skonfiguruj Spring Boot tak, by używał kontenera Mongo zamiast lokalnej bazy. */
    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        mongo.start();
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }

    /** Umożliwia bezpośrednią pracę z dokumentami w MongoDB (seed/cleanup). */
    @Autowired MongoTemplate mongoTemplate;

    /** Czyścimy testową bazę danych przed każdym testem, aby uniknąć zależności między testami. */
    @BeforeEach
    void cleanDb() {
        mongoTemplate.getDb().drop();
    }

    /**
     * <h3>Scenariusz: utworzenie nowego artysty</h3>
     * <ol>
     *   <li>Wysyłamy <code>POST /artists</code> z JSON: <code>{"name":"Queen"}</code>.</li>
     *   <li>Oczekujemy <b>201 Created</b> i nagłówka <b>Location</b> w formacie <code>/artists/{id}</code>.</li>
     *   <li>Weryfikujemy, że nowy artysta jest widoczny w <code>GET /artists?name=Que&page=0&size=5</code>.</li>
     * </ol>
     */
    @Test
    @DisplayName("POST /artists — tworzy artystę i zwraca Location z /artists/{id}")
    void should_create_artist_and_return_location() {
        // when: tworzymy zasób
        String location = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Queen"))
                .post("http://localhost:8080/artists")
                .then()
                .statusCode(201)
                .header("Location", allOf(startsWith("/artists/"), notNullValue()))
                .extract().header("Location");

        // then: zasób jest osiągalny po filtrze prefiksu
        RestAssured.given()
                .get("http://localhost:8080/artists?name=Que&page=0&size=5")
                .then()
                .statusCode(200)
                .body("name", hasItem("Queen"));
    }

    /**
     * <h3>Scenariusz: usunięcie istniejącego artysty po ID</h3>
     * <ol>
     *   <li>Najpierw tworzymy artystę przez API (POST) i pobieramy <code>{id}</code> z nagłówka Location.</li>
     *   <li>Wywołujemy <code>DELETE /artists/{id}</code> i oczekujemy <b>204 No Content</b>.</li>
     *   <li>Potwierdzamy, że zasób nie jest już zwracany przez <code>GET /artists?name=Temp</code>.</li>
     * </ol>
     */
    @Test
    @DisplayName("DELETE /artists/{id} — usuwa artystę i zwraca 204")
    void should_delete_artist_by_id() {
        // seed via API (żeby mieć poprawny id wygenerowany przez aplikację)
        String location = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Temp Artist"))
                .post("http://localhost:8080/artists")
                .then()
                .statusCode(201)
                .extract().header("Location");

        // wydobywamy {id} z Location: "/artists/{id}"
        String id = location.substring(location.lastIndexOf('/') + 1);

        // when: usuwamy zasób
        RestAssured.given()
                .delete("http://localhost:8080/artists/" + id)
                .then()
                .statusCode(204);

        // then: brak zasobu przy filtrze prefixu "Temp"
        RestAssured.given()
                .get("http://localhost:8080/artists?name=Temp&page=0&size=5")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    /**
     * <h3>Scenariusz: aktualizacja (PUT) nazwy artysty</h3>
     * <p>Ten test jest oznaczony jako <em>opcjonalny</em> — jeśli w zadaniu nie wymagamy
     * aktualizacji, można go tymczasowo wyłączyć adnotacją <code>@Disabled</code>.
     * Pokazuje on jednak pełen kontrakt dla aktualizacji:</p>
     * <ul>
     *   <li><b>PUT /artists/{id}</b> przyjmuje JSON z nową nazwą, np. <code>{"name":"Aerosmith (US)"}</code>.</li>
     *   <li>Zwraca <b>200 OK</b> oraz body zaktualizowanego zasobu (co najmniej pole <code>name</code>).</li>
     *   <li>Po aktualizacji <code>GET /artists?name=Aerosmith (US)</code> widzi nową nazwę.</li>
     * </ul>
     */
    @Test
    @DisplayName("PUT /artists/{id} — aktualizuje nazwę i zwraca 200 z JSON")
    void should_update_artist_name() {
        // given: mamy utworzonego artystę
        String location = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Aerosmith"))
                .post("http://localhost:8080/artists")
                .then()
                .statusCode(201)
                .extract().header("Location");
        String id = location.substring(location.lastIndexOf('/') + 1);

        // when: zmieniamy nazwę przez PUT
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Aerosmith (US)"))
                .put("http://localhost:8080/artists/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Aerosmith (US)"));

        // then: filtr po nowym prefiksie zwraca rekord
        RestAssured.given()
                .get("http://localhost:8080/artists?name=Aerosmith (US)&page=0&size=5")
                .then()
                .statusCode(200)
                .body("name", hasItem("Aerosmith (US)"));
    }
}

