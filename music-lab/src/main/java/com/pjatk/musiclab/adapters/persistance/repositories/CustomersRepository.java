package com.pjatk.musiclab.adapters.persistance.repositories;

import com.pjatk.musiclab.adapters.persistance.MongoCustomerDocument;
import io.micrometer.common.lang.Nullable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CustomersRepository extends MongoRepository<MongoCustomerDocument, String> {
    @Aggregation(pipeline = {
            "{$unwind:  '$invoices'}",
            "{$group:  {_id:  '$email', total: { $sum: {$ifNull:  ['$invoices.total', 0]} }  } }",
            "{ $project: { _id: 0, email: '$_id', total: 1 } }",
            "{$sort:  {total:  -1}}"
    })
    List<SalesPerCustomer> salesPerCustomer();

    @Aggregation(pipeline = {
            // (1) dopasowanie klienta po _id albo brak filtra gdy id == null
            "{ \"$match\": { \"$expr\": { \"$or\": [" +
                    "{ \"$eq\": [ ?0, null ] }," +
                    "{ \"$eq\": [ { \"$toString\": \"$_id\" }, ?0 ] }" +
                    "] } } }",

            // (2) invoices
            "{ \"$unwind\": \"$invoices\" }",

            // (3) ym = YYYY/MM niezależnie od typu (Date/String)
            "{ \"$set\": { " +
                    "\"ym\": { \"$cond\": [" +
                    "{ \"$eq\": [ { \"$type\": \"$invoices.invoice_date\" }, \"date\" ] }," +
                    "{ \"$dateToString\": { \"format\": \"%Y/%m\", \"date\": \"$invoices.invoice_date\" } }," +
                    "{ \"$replaceAll\": { " +
                    "\"input\": { \"$substrBytes\": [ \"$invoices.invoice_date\", 0, 7 ] }, " +
                    "\"find\": \"-\", " +
                    "\"replacement\": \"/\" } }" +
                    "] } } }",

            // (4) brak filtra dat, bo from/to null – ale zostawiamy warunek ogólny
            "{ \"$match\": { \"$expr\": { \"$and\": [" +
                    "{ \"$or\": [ { \"$eq\": [ ?1, null ] }, { \"$gte\": [ \"$ym\", ?1 ] } ] }," +
                    "{ \"$or\": [ { \"$eq\": [ ?2, null ] }, { \"$lte\": [ \"$ym\", ?2 ] } ] }" +
                    "] } } }",

            // (5) group
            "{ \"$group\": { \"_id\": \"$ym\", " +
                    "\"total\": { \"$sum\": { \"$ifNull\": [ \"$invoices.total\", 0 ] } } } }",

            // (6) project + sort
            "{ \"$project\": { \"_id\": 0, \"yearMonth\": \"$_id\", \"total\": 1 } }",
            "{ \"$sort\": { \"yearMonth\": 1 } }"
    })
    List<SalesPerMonth> salesByMonth(String id, String from, String to);




    @Aggregation(pipeline = {
            "{ $unwind: '$invoices' }",
            "{ $group: { _id: '$address.country', total: { $sum: { $ifNull: ['$invoices.total', 0] } } } }",
            "{ $project: { _id: 0, country: '$_id', total: { $round: ['$total', 2] } } }",
            "{ $sort: { total: -1 } }"
    })
    List<SalesPerCountry> salesByCountry();

}
