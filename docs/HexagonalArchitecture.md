# MusicLab API — Architektura Hexagonalna (Ports & Adapters)

## 🎯 Cel projektu

Celem projektu **MusicLab API** jest stworzenie przykładowej aplikacji REST opartej o **Spring Boot + MongoDB**, z zachowaniem zasad **architektury heksagonalnej (Ports and Adapters)**. Projekt stanowi bazę dydaktyczną do laboratoriów z programowania API REST.

---

## 🧩 Struktura projektu

Aplikacja została zorganizowana w warstwy logiczne, zgodnie z zasadą rozdzielenia odpowiedzialności:

```
com.pjatk.musiclab
│
├── application        # logika przypadków użycia (use cases)
│   ├── port.in        # wejściowe porty (interfejsy dla warstwy web)
│   └── port.out       # wyjściowe porty (interfejsy dla adapterów persistence)
│
├── adapters
│   ├── web            # adapter REST (kontrolery HTTP)
│   └── persistance    # adapter bazy danych MongoDB
│
├── domain             # logika domenowa, model i encje biznesowe
│
└── MusicLabApplication.java   # klasa uruchomieniowa Spring Boot
```


## 🏗️ Architektura hexagonalna — idea

Architektura hexagonalna (Ports & Adapters) zakłada rozdzielenie **logiki aplikacji (core)** od **zewnętrznych zależności** takich jak bazy danych, interfejsy REST, kolejki, pliki itp.

### Kluczowe elementy:

| Warstwa            | Rola                                                         | Implementacja w projekcie                                                       |
| ------------------ | ------------------------------------------------------------ | ------------------------------------------------------------------------------- |
| **Domain**         | Model biznesowy, czysta logika bez zależności od frameworków | Rekordy `Artist`, `FlattenedTrack`                                              |
| **Application**    | Przypadki użycia (use cases) oraz porty wejścia/wyjścia      | `ArtistQueryService`, `ListArtistsQuery`, `SearchTracksQuery`, `ArtistReadPort` |
| **Adapters**       | Integracja ze światem zewnętrznym (MongoDB, HTTP)            | `ArtistMongoRepoAdapter`, `ArtistsController`, `TracksController`               |
| **Infrastructure** | Konfiguracja Spring Boot, uruchomienie aplikacji             | `MusicLabApplication`                                                           |

Dzięki temu:

* warstwa **core** (domain + application) nie zależy od Springa ani MongoDB,
* testy jednostkowe można pisać bez uruchamiania kontekstu Spring,
* łatwo można wymienić adapter (np. Mongo na PostgreSQL) bez zmian w logice aplikacji.

---


## 📂 Kluczowe klasy i ich odpowiedzialność

### 1. Domain

```java
// com.pjatk.musiclab.domain.Artist
public record Artist(String name) {}

// com.pjatk.musiclab.domain.FlattenedTrack
public record FlattenedTrack(String artistName, String trackName, String genre) {}
```

Domena jest czysta, pozbawiona zależności frameworkowych.

---

### 2. Application Layer

**Porty wejściowe** definiują, jakie operacje są dostępne dla świata zewnętrznego:

```java
public interface ListArtistsQuery {
    List<Artist> listByNamePrefix(String prefix, Pageable pageable);
}

public interface SearchTracksQuery {
    List<FlattenedTrack> search(String q, String genre, Pageable pageable);
}
```

**Port wyjściowy** definiuje, jak aplikacja komunikuje się z bazą danych:

```java
public interface ArtistReadPort {
    List<Artist> findByNamePrefix(String prefix, Pageable pageable);
    List<FlattenedTrack> searchTracks(String q, String genre, Pageable pageable);
}
```

**Serwis aplikacyjny** łączy porty wejściowe z wyjściowymi:

```java
@Service
@RequiredArgsConstructor
public class ArtistQueryService implements ListArtistsQuery, SearchTracksQuery {
    private final ArtistReadPort readPort;
}
```

---

### 3. Web Adapter (REST Controllers)

**ArtistsController**:

* obsługuje `GET /artists`
* przyjmuje parametry `name`, `page`, `size`

**TracksController**:

* obsługuje `GET /tracks/search`
* obsługuje filtrowanie po `q`, `genre`, paginację i zwraca spłaszczony model utworów.

---

### 4. Persistence Adapter (MongoDB)

Adapter `ArtistMongoRepoAdapter` implementuje port wyjściowy `ArtistReadPort`.
Korzysta z interfejsu `ArtistsRepository`, opartego na **Spring Data MongoDB**.

```java
@Aggregation(pipeline = {
    "{ $unwind: '$albums' }",
    "{ $unwind: '$albums.tracks' }",
    "{ $match: { 'albums.tracks.genre': ?0 } }",
    "{ $project: { artistName: '$Name', trackName: '$albums.tracks.name', genre: '$albums.tracks.genre' } }"
})
List<TrackAggRow> searchByGenre(String genre, Pageable pageable);
```

Ten adapter odpowiada za:

* filtrację po prefiksie nazwy artysty,
* wyszukiwanie utworów w całej kolekcji (unwind, project, match),
* paginację wyników,
* mapowanie wyników do modelu domenowego.

---

## 🧪 Testy integracyjne

Testy są realizowane przez **Testcontainers** i **RestAssured**:

* `ArtistsApiIT` — testuje endpoint `/artists` z paginacją i filtrowaniem po nazwie.
* `GlobalSearchTracksIT` — testuje endpoint `/tracks/search` z parametrami `q` i `genre`.

Każdy test uruchamia tymczasową instancję **MongoDB** w kontenerze Dockera i zasiewa przykładowe dane.

---

## 🚀 Jak uruchomić projekt

### 1. Wymagania

* Java 17+
* Maven 3.9+
* Docker (dla Testcontainers)

### 2. Uruchomienie aplikacji

#### Opcja 1 — przez Maven

```bash
mvn spring-boot:run
```

#### Opcja 2 — z IDE (IntelliJ IDEA / Eclipse)

Uruchom klasę `MusicLabApplication`.

### 3. Uruchomienie testów integracyjnych

```bash
mvn test
```

Testy automatycznie uruchomią kontener MongoDB, zasieją dane i zweryfikują odpowiedzi API.

---

## 📘 Swagger UI

Aby wygenerować dokumentację API, można dodać zależność:

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>2.6.0</version>
</dependency>
```

Po uruchomieniu aplikacji dokumentacja będzie dostępna pod adresem:

```
http://localhost:8080/swagger-ui.html
```

