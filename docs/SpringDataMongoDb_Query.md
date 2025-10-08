# Spring Data MongoDB – przykłady użycia `@Query`

Poniżej znajdują się przykłady, jak można korzystać z adnotacji `@Query` w repozytoriach Spring Data MongoDB. Wszystkie przykłady dotyczą **kolekcji `cars`**, w której przechowywane są dokumenty reprezentujące samochody. 🚗

---

## 📂 Przykładowy dokument w MongoDB

```json
{
  "_id": "65f8a91f...",
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2020,
  "engine": {
    "type": "petrol",
    "horsepower": 132
  },
  "features": ["AC", "Bluetooth", "ABS"]
}
```

## 📝 Definicja encji w Springu

```java
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document("cars")
public class CarDocument {
  @Id
  private String id;
  private String brand;
  private String model;
  private int year;
  private Engine engine;
  private List<String> features;

  public record Engine(String type, int horsepower) {}
}
```

## 📚 Repozytorium z `@Query`

```java
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.List;

public interface CarRepository extends MongoRepository<CarDocument, String> {

  // 1. Szukanie samochodów po marce (case-insensitive)
  @Query(value = "{ 'brand': { $regex: ?0, $options: 'i' } }")
  List<CarDocument> findByBrandLike(String brand);
}

  // 2. Szukanie samochodów nowszych niż określony rok
  @Query(value = "{ 'year': { $gt: ?0 } }")
  List<CarDocument> findByYearGreaterThan(int year);

  // 3. Szukanie po typie silnika
  @Query(value = "{ 'engine.type': ?0 }")
  List<CarDocument> findByEngineType(String engineType);

  // 4. Szukanie samochodów z określoną cechą (np. ABS)
  @Query(value = "{ 'features': ?0 }")
  List<CarDocument> findByFeature(String feature);

  // 5. Projekcja – zwróć tylko markę i model, bez innych pól
  @Query(value = "{ 'brand': ?0 }", fields = "{ 'brand': 1, 'model': 1 }")
  List<CarDocument> findModelByBrand(String brand);

  // 6. Szukanie z paginacją
  @Query(value = "{ 'brand': { $regex: ?0, $options: 'i' } }")
  List<CarDocument> findByBrandLike(String brand, Pageable pageable);

  // 7. Łączenie warunków – samochody danej marki po 2015 roku
  @Query(value = "{ 'brand': ?0, 'year': { $gt: ?1 } }")
  List<CarDocument> findByBrandAndYearAfter(String brand, int year, Pageable pageable);
```



---

## ⚙️ Jak korzystać z repozytorium
```java
@Autowired
private CarRepository carRepository;

public void demo() {
  // 1. Wszystkie Toyoty
  List<CarDocument> toyotas = carRepository.findByBrandLike("toyota");

  // 2. Samochody młodsze niż 2018
  List<CarDocument> newCars = carRepository.findByYearGreaterThan(2018);

  // 3. Wszystkie elektryczne
  List<CarDocument> electrics = carRepository.findByEngineType("electric");

  // 4. Samochody z ABS
  List<CarDocument> absCars = carRepository.findByFeature("ABS");

  // 5. Modele danej marki
  List<CarDocument> models = carRepository.findModelByBrand("Honda");

  // 6. Pierwsze 3 Toyoty posortowane po roku malejąco
  List<CarDocument> topToyotas = carRepository.findByBrandLike("toyota", 
      PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "year")));

  // 7. BMW po 2015 roku z paginacją
  List<CarDocument> bmws = carRepository.findByBrandAndYearAfter("BMW", 2015, 
      PageRequest.of(0, 10, Sort.by("model")));
}
````

---

## 📌 Podsumowanie

* `@Query` pozwala pisać zapytania MongoDB bezpośrednio w repozytorium. 🛠️
* Parametry oznaczamy jako `?0`, `?1`, itd. (numerowane od zera).
* Obsługiwane są operatory MongoDB (`$regex`, `$gt`, `$lt`, `$in`, `$or`, ...).
* Parametr `fields` umożliwia projekcję – czyli wybór tylko potrzebnych pól.
* Dzięki wsparciu dla `Pageable` łatwo dodać **paginację i sortowanie**. 📑

➡️ Do **prostych i średnio złożonych zapytań** idealnie nadaje się `@Query`.
➡️ Do **agregacji i zaawansowanych operacji** lepiej używać `MongoTemplate` lub API `Aggregation`. 🧩
