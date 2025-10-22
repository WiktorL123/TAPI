package com.pjatk.musiclab.application.port.out;

import io.micrometer.common.lang.Nullable;

import java.math.BigDecimal;
import java.util.Map;

public interface SalesReportQueryPort {
    Map<String, BigDecimal> salesPerCustomerQuery();
    Map<String, BigDecimal> salesByMonthQuery(
            @Nullable String id,
            @Nullable String from,
            @Nullable String to
            );
    Map<String, BigDecimal> salesByCountry();
}
