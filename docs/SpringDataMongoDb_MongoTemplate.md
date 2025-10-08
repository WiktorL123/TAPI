# Spring Data MongoDB – przykłady użycia `MongoTemplate`

Poniżej znajdują się przykłady, jak można korzystać z klasy **`MongoTemplate`** do wykonywania zapytań w MongoDB. Wszystkie przykłady dotyczą **kolekcji `cars`**, w której przechowywane są dokumenty reprezentujące samochody. 🚗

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

---

## 📚 Przykłady z `MongoTemplate`

### 1. Wyszukiwanie samochodów po marce (case-insensitive)

```java
Query query = new Query();
query.addCriteria(Criteria.where("brand").regex("^Toyota$", "i"));
List<CarDocument> cars = mongoTemplate.find(query, CarDocument.class);
```

### 2. Samochody nowsze niż określony rok

```java
Query query = new Query();
query.addCriteria(Criteria.where("year").gt(2018));
List<CarDocument> cars = mongoTemplate.find(query, CarDocument.class);
```

### 3. Szukanie po typie silnika

```java
Query query = new Query();
query.addCriteria(Criteria.where("engine.type").is("electric"));
List<CarDocument> electrics = mongoTemplate.find(query, CarDocument.class);
```

### 4. Szukanie samochodów z określoną cechą (np. ABS)

```java
Query query = new Query();
query.addCriteria(Criteria.where("features").is("ABS"));
List<CarDocument> absCars = mongoTemplate.find(query, CarDocument.class);
```

### 5. Projekcja – tylko marka i model

```java
Query query = new Query();
query.addCriteria(Criteria.where("brand").is("Honda"));
query.fields().include("brand").include("model").exclude("_id");
List<CarDocument> models = mongoTemplate.find(query, CarDocument.class);
```

### 6. Stronicowanie i sortowanie

```java
Query query = new Query();
query.addCriteria(Criteria.where("brand").is("Toyota"));
query.with(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "year")));
List<CarDocument> toyotas = mongoTemplate.find(query, CarDocument.class);
```

### 7. Złożone warunki – samochody wyprodukowane po 2015 roku z silnikiem benzynowym lub elektrycznym

```java
Query query = new Query();
query.addCriteria(new Criteria().andOperator(
    Criteria.where("year").gt(2015),
    new Criteria().orOperator(
        Criteria.where("engine.type").is("petrol"),
        Criteria.where("engine.type").is("electric")
    )
));
List<CarDocument> cars = mongoTemplate.find(query, CarDocument.class);
```

### 8. Agregacja – średnia mocy silników w danej marce

```java
Aggregation agg = Aggregation.newAggregation(
    Aggregation.match(Criteria.where("brand").is("Toyota")),
    Aggregation.group("brand").avg("engine.horsepower").as("avgHp")
);
AggregationResults<Document> results = mongoTemplate.aggregate(agg, "cars", Document.class);
for (Document d : results) {
  System.out.println(d.toJson());
}
```

---

## ⚙️ Podsumowanie

* `MongoTemplate` daje pełną kontrolę nad zapytaniami do MongoDB. 🛠️
* Możesz tworzyć złożone warunki za pomocą `Criteria` (`$gt`, `$lt`, `$or`, `$in`, itp.).
* `Query` wspiera sortowanie i paginację (`.with(Pageable)`).
* `fields()` pozwala ograniczyć zwracane pola (projekcja).
* `Aggregation` umożliwia korzystanie z pipeline’ów MongoDB dla bardziej zaawansowanych operacji. 📊
