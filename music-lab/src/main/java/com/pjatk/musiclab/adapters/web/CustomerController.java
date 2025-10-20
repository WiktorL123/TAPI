package com.pjatk.musiclab.adapters.web;

import com.pjatk.musiclab.application.CustomerReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerReportsService service;
    @GetMapping(value = "/reports/customers.png", produces = "image/png")
    public @ResponseBody byte[] showReports(){
       return service.showReports();
    }
}
