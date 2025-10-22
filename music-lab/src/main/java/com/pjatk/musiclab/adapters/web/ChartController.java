package com.pjatk.musiclab.adapters.web;

import com.pjatk.musiclab.application.port.in.GenerateReportUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.awt.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/charts")
public class ChartController {
    private final GenerateReportUseCase service;
    @GetMapping(value = "/sales-per-customer.png", produces = "image/png")
    public @ResponseBody byte[] generateSalesPerCustomerReport(){
       return service.generateSalesPerCustomerReport();
    }
    @GetMapping(value = "/sales-by-month.png", produces = "image/png")
    public @ResponseBody byte[]  generateSalesByMonthReport(
            @RequestParam(name = "customerId", required = false) String customerId,
            @RequestParam(name = "from", required = false) String from,
            @RequestParam(name = "to", required = false) String to
    ){
       return  service.generateSalesByMonthReport(customerId, from, to);
    }
    @GetMapping(value = "/sales-per-country.png", produces = "image/png")
    public @ResponseBody byte[] generateSalesPerCountryReport(){
        return  service.generateSalesByCountryReport();
    }
}
