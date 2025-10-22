package com.pjatk.musiclab.adapters.persistance;

import com.pjatk.musiclab.adapters.persistance.repositories.CustomersRepository;
import com.pjatk.musiclab.application.port.out.SalesReportQueryPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.pjatk.musiclab.adapters.persistance.repositories.SalesPerCountry;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class MongoCustomerAdapter implements SalesReportQueryPort {
    private final CustomersRepository customersRepository ;

    @Override
    public Map<String, BigDecimal> salesPerCustomerQuery() {
        var raports = customersRepository.salesPerCustomer();
        var reportsMap = raports
                .stream()
                .collect(Collectors
                        .toMap(
                                report ->report.email(),
                                report->report.total()
                        ));
        return  reportsMap;

    }
    public Map<String, BigDecimal> salesByMonthQuery(String id, String from, String to){
        return customersRepository.salesByMonth(id, from, to)
                .stream()
                .collect(Collectors
                        .toMap(
                                report ->report.yearMonth(),
                                report->report.total()
                        ));
    }

    @Override
    public Map<String, BigDecimal> salesByCountry() {
        return customersRepository
                .salesByCountry()
                .stream()
                .collect(Collectors
                        .toMap(
                               sale->sale.country(),
                                sale->sale.total()
                        ));

    }
}
