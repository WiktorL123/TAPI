package com.pjatk.musiclab.application.port.out;

import java.math.BigDecimal;
import java.util.Map;

public interface SalesReportQueryPort {
    Map<String, BigDecimal> salesPerCustomerQuery();
}
