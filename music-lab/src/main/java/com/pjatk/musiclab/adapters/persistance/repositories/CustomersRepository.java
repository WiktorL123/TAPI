package com.pjatk.musiclab.adapters.persistance.repositories;

import com.pjatk.musiclab.adapters.persistance.MongoCustomerDocument;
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
}
