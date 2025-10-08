# 📘 Repozytorium – Laboratoria z MongoDB i Spring Boot

To repozytorium zawiera materiały dydaktyczne oraz projekt do zajęć laboratoryjnych z tematyki **Spring Boot + MongoDB**.

---

## 📂 Struktura repozytorium

### 1. `database/`

Zawiera materiały potrzebne do uruchomienia bazy danych:

* **Skrypty z danymi** do zaimportowania do MongoDB (kolekcja `artists`).
* **Instrukcję uruchomienia MongoDB w Dockerze** – plik z przykładową konfiguracją `docker-compose.yml`.
* **Instrukcję konfiguracji DataGrip** – jak podłączyć się do bazy MongoDB i eksplorować dane.

### 2. `docs/`

Dokumentacja z przykładami użycia MongoDB w Springu:

* **Repozytoria z adnotacją `@Query`** – przykłady jak tworzyć zapytania bezpośrednio w interfejsach repozytoriów.
* **MongoTemplate** – przykłady użycia klasy `MongoTemplate` do pisania zapytań i agregacji.

### 3. `music-lab/`

Projekt w Spring Boot, który będzie podstawą ćwiczeń:

* **Szkielet aplikacji** zintegrowanej z MongoDB.
* **Testy integracyjne** przygotowane w folderze `src/test` – prowadzą studenta krok po kroku do implementacji wymaganych endpointów.
* **Plik `README.md`** w tym katalogu zawiera dokładny opis zadania do wykonania przez studenta.

---

## 🚀 Jak rozpocząć pracę

1. Uruchom MongoDB przy pomocy Dockera (patrz katalog `database/`).
2. Zaimportuj dane startowe (skrypt w katalogu `database/`).
3. Otwórz projekt `music-lab/` w IntelliJ IDEA.
4. Uruchom testy integracyjne – na początku będą czerwone 🔴.
5. Zaimplementuj brakujące elementy aplikacji w Spring Boot, aż testy przejdą na zielono 🟢.

---

## 🎯 Cel zajęć

Celem laboratoriów jest:

* poznanie praktycznego użycia **MongoDB** z **Spring Boot**,
* zrozumienie różnych sposobów dostępu do danych: `@Query` oraz `MongoTemplate`,
* implementacja REST API w oparciu o dane w MongoDB,
* zdobycie doświadczenia w pracy z testami integracyjnymi prowadzącymi implementację.

---

## 📖 Materiały dodatkowe

* [Dokumentacja Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/docs/current/reference/html/)
* [Oficjalna dokumentacja MongoDB](https://www.mongodb.com/docs/)
