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
 * Testy integracyjne dla endpointów PNG generujących wykresy z XChart:
 *
 * <ul>
 *   <li>{@code GET /charts/sales-per-customer.png} – Bar Chart (suma sprzedaży per klient),</li>
 *   <li>{@code GET /charts/sales-by-month.png} – Line Chart (suma sprzedaży per miesiąc),</li>
 *   <li>{@code GET /charts/sales-by-country.png} – Pie Chart (udział sprzedaży per kraj).</li>
 * </ul>
 *
 * <p>Konfiguracja zgodna z wcześniejszymi testami:
 * <ul>
 *   <li>{@code @SpringBootTest(webEnvironment = DEFINED_PORT)}</li>
 *   <li>{@code Testcontainers} z obrazem {@code mongo:7}</li>
 *   <li>Seed danych do kolekcji {@code customers} przed każdym testem</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Testcontainers
public class ChartsApiIT {

    /** Tymczasowa baza MongoDB zarządzana przez Testcontainers (konfiguracja jak w poprzednich testach). */
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    /** Wstrzykuje do Springa URI kontenera MongoDB. */
    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        mongo.start();
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }

    /** Bezpośredni dostęp do bazy dla seedowania danych. */
    @Autowired MongoTemplate mongoTemplate;

    /** Zachowujemy id jednego z klientów, aby przetestować filtr {@code customerId}. */
    String customerIdForFilter;

    /**
     * Seed przykładowych danych do kolekcji {@code customers}.
     *
     * <p>Dane obejmują:
     * <ul>
     *   <li>Klienta z Norwegii z fakturami (2021/1 i 2023/8),</li>
     *   <li>Klienta z USA z fakturami (2021/2 i 2023/11).</li>
     * </ul>
     * Te wartości wystarczą, by agregacje dla wszystkich trzech wykresów zwracały niepuste wyniki.
     */

    @BeforeEach
    void seed() {
        // Czyścimy bazę testową
        mongoTemplate.getDb().drop();

        var col = mongoTemplate.getDb().getCollection("customers");

        // === Klient #1 (Norway) – dwie faktury ===
        var address1 = new org.bson.Document()
                .append("street", "Ullevålsveien 14")
                .append("city", "Oslo")
                .append("state", null)
                .append("country", "Norway")
                .append("postal_code", "0171");

        var billing1a = new org.bson.Document()
                .append("address", "Theodor-Heuss-Straße 34")
                .append("city", "Stuttgart")
                .append("state", null)
                .append("country", "Germany")
                .append("postal_code", "70174");

        var invoice1a = new org.bson.Document()
                .append("source_id", 1)
                .append("invoice_date", "2021/1/1")
                .append("billing", billing1a)
                .append("total", 1.98)
                .append("lines", List.of(
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("track_id", 2)
                                .append("unit_price", 0.99)
                                .append("quantity", 1),
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("track_id", 4)
                                .append("unit_price", 0.99)
                                .append("quantity", 1)
                ));

        var billing1b = new org.bson.Document()
                .append("address", "Theodor-Heuss-Straße 34")
                .append("city", "Stuttgart")
                .append("state", null)
                .append("country", "Germany")
                .append("postal_code", "70174");

        var invoice1b = new org.bson.Document()
                .append("source_id", 164)
                .append("invoice_date", "2023/8/21")
                .append("billing", billing1b)
                .append("total", 3.96)
                .append("lines", List.of(
                        new org.bson.Document().append("source_id", 881).append("track_id", 1849).append("unit_price", 0.99).append("quantity", 1),
                        new org.bson.Document().append("source_id", 882).append("track_id", 1853).append("unit_price", 0.99).append("quantity", 1),
                        new org.bson.Document().append("source_id", 883).append("track_id", 1857).append("unit_price", 0.99).append("quantity", 1),
                        new org.bson.Document().append("source_id", 884).append("track_id", 1861).append("unit_price", 0.99).append("quantity", 1)
                ));

        var c1 = new org.bson.Document()
                .append("first_name", "Bjørn")
                .append("last_name", "Hansen")
                .append("email", "bjorn.hansen@yahoo.no")
                .append("address", address1)
                .append("invoices", List.of(invoice1a, invoice1b));

        var saved1 = col.insertOne(c1);
        customerIdForFilter = saved1.getInsertedId().asObjectId().getValue().toHexString();


        // === Klient #2 (USA) – dwie faktury ===
        var address2 = new org.bson.Document()
                .append("street", "Main 1")
                .append("city", "NYC")
                .append("state", "NY")
                .append("country", "USA")
                .append("postal_code", "10001");

        var billing2a = new org.bson.Document()
                .append("address", "5th Ave")
                .append("city", "NYC")
                .append("state", "NY")
                .append("country", "USA")
                .append("postal_code", "10001");

        var invoice2a = new org.bson.Document()
                .append("source_id", 10)
                .append("invoice_date", "2021/2/11")
                .append("billing", billing2a)
                .append("total", 13.86)
                .append("lines", List.of(
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("track_id", 248)
                                .append("unit_price", 0.99)
                                .append("quantity", 1)
                ));

        var billing2b = new org.bson.Document()
                .append("address", "5th Ave")
                .append("city", "NYC")
                .append("state", "NY")
                .append("country", "USA")
                .append("postal_code", "10001");

        var invoice2b = new org.bson.Document()
                .append("source_id", 181)
                .append("invoice_date", "2023/11/23")
                .append("billing", billing2b)
                .append("total", 5.94)
                .append("lines", List.of(
                        new org.bson.Document()
                                .append("source_id", 986)
                                .append("track_id", 2527)
                                .append("unit_price", 0.99)
                                .append("quantity", 1)
                ));

        var c2 = new org.bson.Document()
                .append("first_name", "Alice")
                .append("last_name", "Wonder")
                .append("email", "alice@example.com")
                .append("address", address2)
                .append("invoices", List.of(invoice2a, invoice2b));

        col.insertOne(c2);
    }


    /**
     * {@code GET /charts/sales-per-customer.png}
     * <p>Sprawdza, czy endpoint zwraca PNG i niepustą treść obrazu.
     */
    @Test
    void should_return_bar_chart_sales_per_customer_as_png() {
        RestAssured.given()
                .get("http://localhost:8080/charts/sales-per-customer.png")
                .then()
                .statusCode(200)
                .contentType("image/png")
                .body(Matchers.not(Matchers.empty()));
    }

    /**
     * {@code GET /charts/sales-by-month.png}
     * <p>Wariant globalny (bez filtrów) – powinien zwrócić PNG.
     */
    @Test
    void should_return_line_chart_sales_by_month_global_as_png() {
        RestAssured.given()
                .get("http://localhost:8080/charts/sales-by-month.png")
                .then()
                .statusCode(200)
                .contentType("image/png")
                .body(Matchers.not(Matchers.empty()));
    }

    /**
     * {@code GET /charts/sales-by-month.png?customerId=...&from=YYYY-MM&to=YYYY-MM}
     * <p>Wariant z filtrem po kliencie i zakresie czasu – powinien zwrócić PNG.
     */
    @Test
    void should_return_line_chart_sales_by_month_filtered_as_png() {
        RestAssured.given()
                .queryParam("customerId", customerIdForFilter)
                .queryParam("from", "2021-01")
                .queryParam("to", "2024-12")
                .get("http://localhost:8080/charts/sales-by-month.png")
                .then()
                .statusCode(200)
                .contentType("image/png")
                .body(Matchers.not(Matchers.empty()));
    }

    /**
     * {@code GET /charts/sales-by-country.png}
     * <p>Sprawdza, czy endpoint zwraca PNG i niepustą treść obrazu.
     */
    @Test
    void should_return_pie_chart_sales_by_country_as_png() {
        RestAssured.given()
                .get("http://localhost:8080/charts/sales-by-country.png")
                .then()
                .statusCode(200)
                .contentType("image/png")
                .body(Matchers.not(Matchers.empty()));
    }
}