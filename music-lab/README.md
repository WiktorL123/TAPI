# 🧪 Zadanie laboratoryjne — MusicLab API

## 🎯 Cel zadania

Twoim zadaniem jest rozbudowanie projektu **MusicLab API** o możliwość **dodawania**, **usuwania** oraz (opcjonalnie) **aktualizacji** zasobu artystów. Projekt oparty jest o **architekturę heksagonalną (Ports & Adapters)**, dlatego Twoje rozwiązanie musi zachować ten podział na warstwy.

Zadanie jest **zaliczone w pełni**, jeśli wszystkie dostarczone **testy integracyjne przechodzą na zielono ✅**.

---

## 📋 Zakres prac

### 1️⃣ Dodawanie artystów (POST /artists)

* Endpoint: `POST /artists`
* Dane wejściowe (JSON):

  ```json
  {
    "name": "Queen"
  }
  ```
* Oczekiwana odpowiedź:

  * **HTTP 201 Created**
  * Nagłówek `Location: /artists/{id}` wskazujący na nowo utworzony zasób.
  * Zapis do kolekcji MongoDB (`artists`), gdzie pole w dokumencie nazywa się **`Name`** (duże N).

---

### 2️⃣ Usuwanie artystów (DELETE /artists/{id})

* Endpoint: `DELETE /artists/{id}`
* Oczekiwana odpowiedź:

  * **HTTP 204 No Content**
  * Brak ciała odpowiedzi.
  * Po usunięciu, zapytanie `GET /artists?name=...` nie powinno zwracać usuniętego artysty.

---

### 3️⃣ Aktualizacja artysty (opcjonalnie)

* Endpoint: `PUT /artists/{id}`
* Dane wejściowe (JSON):

  ```json
  {
    "name": "Aerosmith (US)"
  }
  ```
* Oczekiwana odpowiedź:

  * **HTTP 200 OK**
  * Zaktualizowany obiekt JSON z nową nazwą artysty.

Ta część jest **opcjonalna**.

---

## ⚙️ Wymagania techniczne

1. **Architektura** musi pozostać zgodna z wzorcem **Ports & Adapters**:

   * Dodaj odpowiednie porty `ArtistWritePort` i `ArtistCommandService`.
   * Utwórz adapter `ArtistMongoCommandAdapter` obsługujący zapisy i usuwanie w MongoDB.
   * Kontroler `ArtistsController` powinien wywoływać metody z warstwy `application`.

2. **Baza danych:** MongoDB (Testcontainers uruchamia instancję automatycznie podczas testów).

3. **Model danych:** korzystaj z istniejącej klasy `MongoArtistDocument`:

   ```java
   @Document("artists")
   public class MongoArtistDocument {
       @Id private String id;
       private String Name;
       private List<Album> albums;
   }
   ```

4. **Weryfikacja poprawności:** projekt musi przechodzić testy integracyjne:

   * `ArtistsApiIT` (czytanie artystów)
   * `GlobalSearchTracksIT` (wyszukiwanie utworów)
   * `ArtistsMutationsIT` (dodawanie / usuwanie / update)

---

## 🧠 Wskazówki

* Zadbaj o poprawne mapowanie nazw pól (`name` ↔ `Name`).
* Waliduj dane wejściowe: jeśli `name` jest puste lub null, zwróć **400 Bad Request**.
* Możesz wykorzystać `ResponseEntity.created(URI).build()` do zwrócenia statusu 201.
* W testach identyfikator `{id}` jest wydobywany z nagłówka `Location`, więc musi być poprawny.

---

## 🧩 Struktura katalogów

```
com.pjatk.musiclab
├── domain
├── application
│   ├── port.in
│   ├── port.out
│   └── service
├── adapters
│   ├── web
│   └── persistance
└── MusicLabApplication.java
```

---

## 🧪 Uruchomienie testów

```bash
mvn test
```

Jeśli wszystkie testy `ArtistsMutationsIT` przejdą pozytywnie — zadanie uznaje się za wykonane 💚.

---

##

