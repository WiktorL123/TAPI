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
            "{ \"$unwind\": \"$invoices\" }",
            "{ \"$addFields\": { \"ym\": { \"$substr\": [\"$invoices.invoice_date\", 0, 7] } } }",
            "{ \"$match\": { \"$expr\": { \"$and\": [" +
                    "{ \"$or\": [ { \"$eq\": [ ?0, null ] }, { \"$eq\": [ \"$email\", ?0 ] } ] }," +
                    "{ \"$or\": [ { \"$eq\": [ ?1, null ] }, { \"$gte\": [ \"$ym\", ?1 ] } ] }," +
                    "{ \"$or\": [ { \"$eq\": [ ?2, null ] }, { \"$lte\": [ \"$ym\", ?2 ] } ] }" +
                    "] } } }",
            "{ \"$group\": { \"_id\": \"$ym\", \"total\": { \"$sum\": { \"$ifNull\": [ \"$invoices.total\", 0 ] } } } }",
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
