package com.pjatk.musiclab.application;

import com.pjatk.musiclab.application.port.in.GenerateReportUseCase;
import com.pjatk.musiclab.application.port.out.ChartGeneratorPort;
import com.pjatk.musiclab.application.port.out.SalesReportQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerReportsService implements GenerateReportUseCase {
    private final SalesReportQueryPort adapter;
    private final ChartGeneratorPort chartGenerator;

    private List<Number> bigDecimalToNumber(List<BigDecimal> list){
     return list.stream()
                .map(v->(Number) v.doubleValue())
                .toList();
    }

    @Override
    public byte[] generateSalesPerCustomerReport() {
        var raports =  adapter.salesPerCustomerQuery();
        List<String> emails = new ArrayList<>(raports.keySet());
        List<Number> totals = raports.values().
                stream().
                map(v->(Number) v.doubleValue()).
                toList();
        raports.forEach((key, value) -> System.out.println("email: " + key + " value: " + value));

        return chartGenerator.generateBarChart(emails, totals );
    }

    @Override
    public byte[] generateSalesByMonthReport(String customerId, String from, String to) {
        System.out.println(customerId);
        var byMonthReports = adapter.salesByMonthQuery(customerId, from, to);
        System.out.println("By month:");
        byMonthReports.forEach((k, v) -> System.out.println("year month: "+ k + " total "+ v));
        List<String> yearMonths = new ArrayList<>(byMonthReports.keySet());
        var totals = byMonthReports
                .values()
                .stream()
                .toList();
        var numbers = bigDecimalToNumber(totals);
        return chartGenerator.generateLineChart(yearMonths, numbers);
//        return new byte[0];
    }

    @Override
    public byte[] generateSalesByCountryReport() {
        Map<String, Number> chartData = adapter.salesByCountry().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().doubleValue(), // BigDecimal → Number
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return chartGenerator.generatePieChart(chartData);

//        var reports =  adapter.salesByCountry();
//        reports.forEach((v, k) -> System.out.println(v +"  " +k));
//        return new byte[0];
    }

}
