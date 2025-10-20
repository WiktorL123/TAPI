package com.pjatk.musiclab.application;

import com.pjatk.musiclab.adapters.persistance.MongoCustomerAdapter;
import com.pjatk.musiclab.application.port.in.ChartGeneratorPort;
import com.pjatk.musiclab.application.port.out.SalesReportQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerReportsService {
    private final SalesReportQueryPort adapter;
    private final ChartGeneratorPort chartGenerator;

    public byte[] showReports(){
      var raports =  adapter.salesPerCustomerQuery();
      List<String> emails = new ArrayList<>(raports.keySet());
      List<Number> totals = raports.values().
              stream().
              map(v->(Number) v.doubleValue()).
              toList();
      raports.forEach((key, value) -> System.out.println("email: " + key + " value: " + value));

      return chartGenerator.generateBarChart(emails, totals );
    }
}
