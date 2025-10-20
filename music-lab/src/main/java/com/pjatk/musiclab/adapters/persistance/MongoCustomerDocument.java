package com.pjatk.musiclab.adapters.persistance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document("customers")
public class MongoCustomerDocument {
    @Id
    private String id;
    private Integer sourceId;
    private String firstName;
    private String lastName;
    private String email;
    private String Phone;
    private Address address;
    private List<Invoice> invoices;

    public record Address(String street, String city, String state, String country, String postalCode){}
    public record Invoice(Integer sourceId, LocalDate invoiceDate, Address billingAddress, BigDecimal total, List<InvoiceLine> lines){}
    public record InvoiceLine(Integer sourceId, Integer trackId, BigDecimal unitPrice, Integer quantity){}
}
