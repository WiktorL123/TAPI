package com.pjatk.musiclab.adapters.persistance;

import com.pjatk.musiclab.adapters.persistance.repositories.CustomersRepository;
import com.pjatk.musiclab.adapters.persistance.repositories.SalesPerMonth;
import com.pjatk.musiclab.application.port.out.SalesReportQueryPort;
import java.util.LinkedHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.pjatk.musiclab.adapters.persistance.repositories.SalesPerCountry;

import java.math.BigDecimal;
import java.util.Comparator;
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
    public Map<String, BigDecimal> salesByMonthQuery(String id, String from, String to) {
        System.out.println("salesByMonthQuery id=" + id + " from=" + from + " to=" + to);

        var rows = customersRepository.salesByMonth(id, from, to);

        rows.forEach(r -> System.out.println("mongo adapter: " + r.yearMonth() + " -> " + r.total()));

        if (rows == null || rows.isEmpty()) {
            return Map.of();
        }

        rows = rows.stream()
                .map(r -> new SalesPerMonth(
                        r.yearMonth().replace('-', '/'),
                        r.total() == null ? BigDecimal.ZERO : r.total()
                ))
                .toList();

        return rows.stream()
                .sorted(Comparator.comparing(SalesPerMonth::yearMonth))
                .collect(Collectors.toMap(
                        SalesPerMonth::yearMonth,
                        SalesPerMonth::total,
                        BigDecimal::add,
                        LinkedHashMap::new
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
