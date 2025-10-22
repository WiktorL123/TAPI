package com.pjatk.musiclab.application.port.in;

import io.micrometer.common.lang.Nullable;

public interface GenerateReportUseCase {
    byte[] generateSalesPerCustomerReport();
    byte[] generateSalesByMonthReport( @Nullable String customerId, @Nullable String from, @Nullable String to);

    byte[] generateSalesByCountryReport();
}
